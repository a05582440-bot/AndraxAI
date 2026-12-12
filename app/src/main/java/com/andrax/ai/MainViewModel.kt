package com.andrax.ai

import android.app.Application
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.rxjava3.RxDataStore
import androidx.datastore.rxjava3.getData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andrax.ai.ai.AIInferenceService
import com.andrax.ai.ai.ChatMessage
import com.andrax.ai.termux.TermuxExecutorService
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : ViewModel() {

    private val dataStore: RxDataStore<Preferences> = RxPreferenceDataStoreBuilder(application, "andrax_ai_prefs").build()
    private val aiService = AIInferenceService.getInstance()
    private val termuxService = TermuxExecutorService.getInstance()

    // State
    private val _messages = MutableStateFlow<MutableList<ChatMessage>>(
        mutableListOf(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatMessage.Role.ASSISTANT,
                content = "مرحباً! أنا مساعد ANDRAX الذكي. يمكنني مساعدتك في:\n" +
                    "• اختبار الاختراق (nmap, sqlmap, metasploit)\n" +
                    "• تحليل الثغرات والأمان\n" +
                    "• تشغيل أوامر Termux مباشرة\n" +
                    "• شرح الأدوات والتقنيات\n\n" +
                    "كيف يمكنني مساعدتك اليوم؟"
            )
        )
    )
    val messages = _messages.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing = _isProcessing.asStateFlow()

    private val _currentModel = MutableStateFlow("phi3:mini")
    val currentModel = _currentModel.asStateFlow()

    private val _termuxStatus = MutableStateFlow(TermuxExecutorService.Status.CHECKING)
    val termuxStatus = _termuxStatus.asStateFlow()

    init {
        loadSettings()
        checkTermuxStatus()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            dataStore.data
                .map { prefs ->
                    prefs[AndraxAIApplication.KEY_SELECTED_MODEL] ?: "phi3:mini"
                }
                .firstOrNull()
                .subscribeOn(Schedulers.io())
                .subscribe { model ->
                    _currentModel.value = model
                    aiService.setModel(model)
                }
        }
    }

    private fun checkTermuxStatus() {
        viewModelScope.launch {
            _termuxStatus.value = TermuxExecutorService.Status.CHECKING
            val status = termuxService.checkTermuxInstallation()
            _termuxStatus.value = status
            
            if (status == TermuxExecutorService.Status.NOT_INSTALLED) {
                installTermux()
            }
        }
    }

    private fun installTermux() {
        viewModelScope.launch {
            _termuxStatus.value = TermuxExecutorService.Status.INSTALLING
            val success = termuxService.installTermuxAndAndrax()
            _termuxStatus.value = if (success) TermuxExecutorService.Status.READY else TermuxExecutorService.Status.ERROR
        }
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank() || _isProcessing.value) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatMessage.Role.USER,
            content = trimmed
        )
        _messages.value = _messages.value.toMutableList().apply { add(userMessage) }
        _isProcessing.value = true

        viewModelScope.launch {
            // Check if it's a command to execute
            if (trimmed.startsWith("!") || trimmed.startsWith("$")) {
                executeTermuxCommand(trimmed.substring(1))
            } else {
                getAIResponse(trimmed)
            }
        }
    }

    private fun getAIResponse(prompt: String) {
        viewModelScope.launch {
            try {
                val response = aiService.generateResponse(prompt, _currentModel.value)
                val assistantMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatMessage.Role.ASSISTANT,
                    content = response
                )
                _messages.value = _messages.value.toMutableList().apply { add(assistantMessage) }
            } catch (e: Exception) {
                val errorMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatMessage.Role.ASSISTANT,
                    content = "خطأ: ${e.message}"
                )
                _messages.value = _messages.value.toMutableList().apply { add(errorMessage) }
            } finally {
                _isProcessing.value = false
            }
        }
    }

    private fun executeTermuxCommand(command: String) {
        viewModelScope.launch {
            try {
                val output = termuxService.executeCommand(command)
                val assistantMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatMessage.Role.ASSISTANT,
                    content = "تم تنفيذ الأمر: \`$command\`",
                    commandOutput = output
                )
                _messages.value = _messages.value.toMutableList().apply { add(assistantMessage) }
            } catch (e: Exception) {
                val errorMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatMessage.Role.ASSISTANT,
                    content = "فشل تنفيذ الأمر: ${e.message}"
                )
                _messages.value = _messages.value.toMutableList().apply { add(errorMessage) }
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun startVoiceInput() {
        // TODO: Implement voice input using SpeechRecognizer
    }

    fun showSettings() {
        val intent = android.content.Intent(application, SettingsActivity::class.java)
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        application.startActivity(intent)
    }

    fun showTermuxTerminal() {
        // TODO: Open full terminal activity
    }

    fun showModelSelector() {
        // TODO: Show model selection dialog
    }

    // Need application reference for settings intent
    private val application: Application
        get() = (this as? androidx.lifecycle.HasDefaultViewModelProviderFactory)
            ?.defaultViewModelProviderFactory
            ?.let { it.create(MainViewModel::class.java) as MainViewModel }
            ?.application ?: throw IllegalStateException("Application not available")
}