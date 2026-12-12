package com.andrax.ai

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.andrax.ai.ai.AIInferenceService
import com.andrax.ai.termux.TermuxExecutorService
import com.andrax.ai.ai.ModelManager

class AndraxAIApplication : Application() {

    companion object {
        @Suppress("UNUSED_PARAMETER")
        fun provideSharedPreferences(context: Context): SharedPreferences =
            context.getSharedPreferences("andrax_ai_prefs", 0)

        val KEY_OLLAMA_URL = "ollama_url"
        val KEY_SELECTED_MODEL = "selected_model"
        val KEY_TERMUX_PATH = "termux_path"
        val KEY_AUTO_START_AI = "auto_start_ai"
        val KEY_THEME = "theme"

        fun logDebug(tag: String, msg: String) {
            if (BuildConfig.DEBUG) {
                Log.d(tag, msg)
            }
        }
        
        fun logError(tag: String, msg: String, tr: Throwable? = null) {
            Log.e(tag, msg, tr)
        }
    }

    override fun onCreate() {
        super.onCreate()
        
        // Initialize AI inference service
        AIInferenceService.initialize(this)
        
        // Initialize Termux executor
        TermuxExecutorService.initialize(this)
        
        // Pre-load models on first run
        ModelManager.initialize(this)
    }
}