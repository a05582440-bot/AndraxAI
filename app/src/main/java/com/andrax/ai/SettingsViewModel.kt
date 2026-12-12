package com.andrax.ai

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andrax.ai.ai.AIInferenceService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : ViewModel() {

    private val prefs: SharedPreferences = application.getSharedPreferences("andrax_ai_prefs", 0)
    private val aiService = AIInferenceService.getInstance()

    private val _selectedModel = MutableStateFlow(prefs.getString("selected_model", "phi3:mini") ?: "phi3:mini")
    val selectedModel = _selectedModel.asStateFlow()

    private val _ollamaUrl = MutableStateFlow(prefs.getString("ollama_url", "http://localhost:11434") ?: "http://localhost:11434")
    val ollamaUrl = _ollamaUrl.asStateFlow()

    private val _autoStart = MutableStateFlow(prefs.getBoolean("auto_start_ai", false))
    val autoStart = _autoStart.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "system") ?: "system")
    val themeMode = _themeMode.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _selectedModel.value = prefs.getString("selected_model", "phi3:mini") ?: "phi3:mini"
        _ollamaUrl.value = prefs.getString("ollama_url", "http://localhost:11434") ?: "http://localhost:11434"
        _autoStart.value = prefs.getBoolean("auto_start_ai", false)
        _themeMode.value = prefs.getString("theme_mode", "system") ?: "system"
        aiService.setModel(_selectedModel.value)
        aiService.setOllamaUrl(_ollamaUrl.value)
    }

    fun selectModel(modelId: String) {
        _selectedModel.value = modelId
        saveSetting("selected_model", modelId)
        aiService.setModel(modelId)
    }

    fun setOllamaUrl(url: String) {
        _ollamaUrl.value = url
        saveSetting("ollama_url", url)
        aiService.setOllamaUrl(url)
    }

    fun setAutoStart(enabled: Boolean) {
        _autoStart.value = enabled
        saveSetting("auto_start_ai", enabled)
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        saveSetting("theme_mode", mode)
    }

    private fun saveSetting(key: String, value: Any) {
        prefs.edit().apply {
            when (value) {
                is String -> putString(key, value)
                is Boolean -> putBoolean(key, value)
            }
        }.apply()
    }
    
    fun finish() {
        // Called from SettingsActivity to finish the activity
        // The actual finish() is called on the activity itself
    }
}