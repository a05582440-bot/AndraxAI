package com.andrax.ai

import android.app.Application
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.rxjava3.getData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andrax.ai.AndraxAIApplication
import com.andrax.ai.ai.AIInferenceService
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : ViewModel() {

    private val dataStore: RxDataStore<Preferences> = AndraxAIApplication.provideDataStore(application)
    private val aiService = AIInferenceService.getInstance()

    private val _selectedModel = MutableStateFlow("phi3:mini")
    val selectedModel = _selectedModel.asStateFlow()

    private val _ollamaUrl = MutableStateFlow("http://localhost:11434")
    val ollamaUrl = _ollamaUrl.asStateFlow()

    private val _autoStart = MutableStateFlow(false)
    val autoStart = _autoStart.asStateFlow()

    private val _themeMode = MutableStateFlow("system")
    val themeMode = _themeMode.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            dataStore.data
                .map { prefs ->
                    prefs[AndraxAIApplication.KEY_SELECTED_MODEL] ?: "phi3:mini"
                }
                .firstOrNull()
                .subscribeOn(Schedulers.io())
                .subscribe { _selectedModel.value = it }

            dataStore.data
                .map { prefs ->
                    prefs[AndraxAIApplication.KEY_OLLAMA_URL] ?: "http://localhost:11434"
                }
                .firstOrNull()
                .subscribeOn(Schedulers.io())
                .subscribe { _ollamaUrl.value = it }

            dataStore.data
                .map { prefs ->
                    prefs[AndraxAIApplication.KEY_AUTO_START_AI] ?: false
                }
                .firstOrNull()
                .subscribeOn(Schedulers.io())
                .subscribe { _autoStart.value = it }
        }
    }

    fun selectModel(modelId: String) {
        _selectedModel.value = modelId
        saveSetting(AndraxAIApplication.KEY_SELECTED_MODEL, modelId)
        aiService.setModel(modelId)
    }

    fun setOllamaUrl(url: String) {
        _ollamaUrl.value = url
        saveSetting(AndraxAIApplication.KEY_OLLAMA_URL, url)
        aiService.setOllamaUrl(url)
    }

    fun setAutoStart(enabled: Boolean) {
        _autoStart.value = enabled
        saveSetting(AndraxAIApplication.KEY_AUTO_START_AI, enabled)
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        saveSetting(AndraxAIApplication.KEY_THEME, mode)
    }

    private fun saveSetting(key: androidx.datastore.preferences.core.Preferences.Key<*>, value: Any) {
        viewModelScope.launch {
            dataStore.updateData { prefs ->
                prefs.toMutablePreferences().apply {
                    when (value) {
                        is String -> putString(key as androidx.datastore.preferences.core.Preferences.Key<String>, value)
                        is Boolean -> putBoolean(key as androidx.datastore.preferences.core.Preferences.Key<Boolean>, value)
                    }
                }.toImmutablePreferences()
            }
            .subscribeOn(Schedulers.io())
            .subscribe()
        }
    }
}