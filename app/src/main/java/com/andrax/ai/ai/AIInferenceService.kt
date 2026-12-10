package com.andrax.ai.ai

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.rxjava3.getData
import com.andrax.ai.AndraxAIApplication
import com.microsoft.onnxruntime.OnnxTensor
import com.microsoft.onnxruntime.OrtEnvironment
import com.microsoft.onnxruntime.OrtSession
import io.reactivex.rxjava3.schedulers.Schedulers
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

class AIInferenceService private constructor(context: Context) {

    private val scope = io.reactivex.rxjava3.core.Scheduler.from(Executors.newSingleThreadExecutor())
    private val ortEnv = OrtEnvironment.getEnvironment()
    private val sessions = ConcurrentHashMap<String, OrtSession>()
    private var currentModel = "phi3:mini"
    private val contextRef = java.lang.ref.WeakReference(context)
    private var ollamaBaseUrl = "http://localhost:11434"

    companion object {
        @Volatile private var INSTANCE: AIInferenceService? = null
        private const val MODEL_DIR = "models"
        private const val TAG = "AIInferenceService"

        fun initialize(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        INSTANCE = AIInferenceService(context.applicationContext)
                    }
                }
            }
        }

        fun getInstance(): AIInferenceService = INSTANCE 
            ?: throw IllegalStateException("AIInferenceService not initialized. Call initialize() first.")

        fun destroy() {
            INSTANCE?.let {
                it.sessions.values.forEach { it.close() }
                it.sessions.clear()
                it.ortEnv.close()
                INSTANCE = null
            }
        }
    }

    fun setModel(modelName: String) {
        currentModel = modelName
        // Save to DataStore
        contextRef.get()?.let { ctx ->
            AndraxAIApplication.provideDataStore(ctx)
                .updateData { prefs ->
                    prefs.mutations().apply {
                        putString(AndraxAIApplication.KEY_SELECTED_MODEL, modelName)
                    }.toImmutablePreferences()
                }
                .subscribeOn(Schedulers.io())
                .subscribe()
        }
    }

    @Throws(Exception::class)
    fun generateResponse(prompt: String, model: String): String {
        // Try local ONNX model first, fallback to Ollama
        return try {
            generateLocalResponse(prompt, model)
        } catch (e: Exception) {
            Log.w(TAG, "Local inference failed, trying Ollama: ${e.message}")
            generateOllamaResponse(prompt, model)
        }
    }

    private fun generateLocalResponse(prompt: String, model: String): String {
        val session = getOrLoadSession(model)
        val inputIds = tokenize(prompt)
        
        // Prepare input tensor
        val inputTensor = OnnxTensor.createTensor(ortEnv, inputIds.toLongArray().toTypedArray())
        
        // Run inference
        val inputs = mapOf("input_ids" to inputTensor)
        val outputs = session.run(inputs)
        
        // Decode output
        val outputTensor = outputs.first().value as Array<LongArray>
        val generatedIds = outputTensor.first()
        
        return detokenize(generatedIds)
    }

    private fun getOrLoadSession(model: String): OrtSession {
        return sessions.getOrPut(model) {
            val modelFile = ensureModelFile(model)
            ortEnv.createSession(modelFile.absolutePath, OrtSession.SessionOptions().apply {
                addConfigEntry("session.use_nnapi", "1") // Use NNAPI acceleration
            })
        }
    }

    private fun ensureModelFile(model: String): File {
        val ctx = contextRef.get() ?: throw IllegalStateException("Context lost")
        val modelsDir = File(ctx.filesDir, MODEL_DIR)
        modelsDir.mkdirs()
        
        val modelFile = File(modelsDir, "$model.onnx")
        if (!modelFile.exists()) {
            downloadModel(model, modelFile)
        }
        return modelFile
    }

    private fun downloadModel(model: String, dest: File) {
        // Download from Hugging Face or local assets
        val assetName = "models/$model.onnx"
        contextRef.get()?.assets?.open(assetName)?.use { input ->
            FileOutputStream(dest).use { output ->
                input.copyTo(output)
            }
        } ?: throw Exception("Model not found in assets: $assetName. Download manually.")
    }

    private fun tokenize(text: String): List<Long> {
        // Simple tokenization - replace with proper tokenizer (BPE/WordPiece)
        // For production, use a real tokenizer from the model
        return text.split(" ").map { it.hashCode().toLong() and 0xFFFFFFFFL }
    }

    private fun detokenize(ids: LongArray): String {
        // Simple detokenization - replace with proper decoder
        return ids.joinToString(" ") { "token_$it" }
    }

    private fun generateOllamaResponse(prompt: String, model: String): String {
        val ctx = contextRef.get() ?: throw IllegalStateException("Context lost")
        val url = "$ollamaBaseUrl/api/generate"
        
        val json = """{
            "model": "$model",
            "prompt": "$prompt",
            "stream": false,
            "options": {
                "temperature": 0.7,
                "top_p": 0.9,
                "num_predict": 512
            }
        }""".trimIndent()

        val client = okhttp3.OkHttpClient()
        val request = okhttp3.Request.Builder()
            .url(url)
            .post(okhttp3.RequestBody.create(json, okhttp3.MediaType.get("application/json")))
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            throw Exception("Ollama request failed: ${response.code()}")
        }

        val responseBody = response.body?.string() ?: throw Exception("Empty response")
        val parsed = com.google.gson.Gson().fromJson(responseBody, Map::class.java)
        return parsed["response"] as String? ?: "No response from Ollama"
    }

    fun setOllamaUrl(url: String) {
        ollamaBaseUrl = url
        contextRef.get()?.let { ctx ->
            AndraxAIApplication.provideDataStore(ctx)
                .updateData { prefs ->
                    prefs.mutations().apply {
                        putString(AndraxAIApplication.KEY_OLLAMA_URL, url)
                    }.toImmutablePreferences()
                }
                .subscribeOn(Schedulers.io())
                .subscribe()
        }
    }

    fun getAvailableModels(): List<String> {
        return listOf("phi3:mini", "qwen2:1.5b", "gemma:2b", "llama3.2:1b", "tinyllama")
    }
}