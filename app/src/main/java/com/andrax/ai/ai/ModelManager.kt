package com.andrax.ai.ai

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.rxjava3.getData
import com.andrax.ai.AndraxAIApplication
import io.reactivex.rxjava3.schedulers.Schedulers
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.util.concurrent.Executors

object ModelManager {

    private const val TAG = "ModelManager"
    private const val MODELS_DIR = "ai_models"
    private const val HUGGINGFACE_BASE = "https://huggingface.co"

    data class ModelInfo(
        val id: String,
        val name: String,
        val sizeMB: Int,
        val description: String,
        val huggingFaceRepo: String,
        val fileName: String,
        val quantization: String = "Q4_K_M"
    )

    val AVAILABLE_MODELS = listOf(
        ModelInfo(
            id = "phi3:mini",
            name = "Phi-3 Mini (3.8B)",
            sizeMB = 2300,
            description = "Microsoft's efficient small model, great for coding and reasoning",
            huggingFaceRepo = "microsoft/Phi-3-mini-4k-instruct-gguf",
            fileName = "Phi-3-mini-4k-instruct-Q4_K_M.gguf"
        ),
        ModelInfo(
            id = "qwen2:1.5b",
            name = "Qwen2 1.5B",
            sizeMB = 1100,
            description = "Alibaba's bilingual model, excellent for Chinese/English",
            huggingFaceRepo = "Qwen/Qwen2-1.5B-Instruct-GGUF",
            fileName = "qwen2-1.5b-instruct-Q4_K_M.gguf"
        ),
        ModelInfo(
            id = "gemma:2b",
            name = "Gemma 2B",
            sizeMB = 1500,
            description = "Google's lightweight open model",
            huggingFaceRepo = "google/gemma-2b-it-GGUF",
            fileName = "gemma-2b-it-Q4_K_M.gguf"
        ),
        ModelInfo(
            id = "llama3.2:1b",
            name = "Llama 3.2 1B",
            sizeMB = 800,
            description = "Meta's smallest Llama, very fast on mobile",
            huggingFaceRepo = "meta-llama/Llama-3.2-1B-Instruct-GGUF",
            fileName = "llama-3.2-1b-instruct-Q4_K_M.gguf"
        ),
        ModelInfo(
            id = "tinyllama",
            name = "TinyLlama 1.1B",
            sizeMB = 650,
            description = "Smallest usable model, runs on any device",
            huggingFaceRepo = "TinyLlama/TinyLlama-1.1B-Chat-v1.0-GGUF",
            fileName = "tinyllama-1.1b-chat-v1.0-Q4_K_M.gguf"
        )
    )

    fun initialize(context: Context) {
        // Check and download default model if needed
        Executors.newSingleThreadExecutor().execute {
            val defaultModel = AVAILABLE_MODELS.first { it.id == "phi3:mini" }
            ensureModelDownloaded(context, defaultModel)
        }
    }

    fun ensureModelDownloaded(context: Context, model: ModelInfo): File {
        val modelsDir = File(context.filesDir, MODELS_DIR)
        modelsDir.mkdirs()
        
        val modelFile = File(modelsDir, model.fileName)
        if (modelFile.exists() && modelFile.length() > model.sizeMB * 1024L * 1024L * 0.9) {
            Log.d(TAG, "Model already exists: ${model.fileName}")
            return modelFile
        }

        Log.i(TAG, "Downloading model: ${model.name} (${model.sizeMB}MB)")
        
        // In production, download from Hugging Face with progress
        // For now, return placeholder - user must download manually
        throw ModelNotDownloadedException(model)
    }

    fun getModelPath(context: Context, modelId: String): File? {
        val model = AVAILABLE_MODELS.firstOrNull { it.id == modelId } ?: return null
        val modelsDir = File(context.filesDir, MODELS_DIR)
        val modelFile = File(modelsDir, model.fileName)
        return if (modelFile.exists()) modelFile else null
    }

    fun isModelDownloaded(context: Context, modelId: String): Boolean {
        return getModelPath(context, modelId) != null
    }

    fun deleteModel(context: Context, modelId: String): Boolean {
        val model = AVAILABLE_MODELS.firstOrNull { it.id == modelId } ?: return false
        val modelFile = File(context.filesDir, MODELS_DIR, model.fileName)
        return modelFile.delete()
    }

    fun getDownloadedModels(context: Context): List<ModelInfo> {
        return AVAILABLE_MODELS.filter { isModelDownloaded(context, it.id) }
    }

    class ModelNotDownloadedException(val model: ModelInfo) : Exception(
        "Model ${model.name} not downloaded. Download from Hugging Face: ${model.huggingFaceRepo}/${model.fileName}"
    )
}