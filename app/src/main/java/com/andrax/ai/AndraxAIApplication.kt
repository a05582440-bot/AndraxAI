package com.andrax.ai

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.rxjava3.RxDataStore
import com.jakewharton.timber.Timber
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.schedulers.Schedulers
import com.andrax.ai.ai.AIInferenceService
import com.andrax.ai.termux.TermuxExecutorService
import com.andrax.ai.ai.ModelManager

class AndraxAIApplication : Application() {

    companion object {
        @Suppress("UNUSED_PARAMETER")
        fun provideDataStore(context: Context): RxDataStore<Preferences> =
            RxPreferenceDataStoreBuilder(context, "andrax_ai_prefs").build()

        val KEY_OLLAMA_URL = stringPreferencesKey("ollama_url")
        val KEY_SELECTED_MODEL = stringPreferencesKey("selected_model")
        val KEY_TERMUX_PATH = stringPreferencesKey("termux_path")
        val KEY_AUTO_START_AI = booleanPreferencesKey("auto_start_ai")
        val KEY_THEME = stringPreferencesKey("theme")
    }

    override fun onCreate() {
        super.onCreate()
        
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashReportingTree())
        }

        // Initialize AI inference service
        AIInferenceService.initialize(this)
        
        // Initialize Termux executor
        TermuxExecutorService.initialize(this)
        
        // Pre-load models on first run
        ModelManager.initialize(this)
    }

    private class CrashReportingTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            // Send to crash reporting service in production
            Log.println(priority, tag ?: "AndraxAI", message)
            t?.printStackTrace()
        }
    }
}