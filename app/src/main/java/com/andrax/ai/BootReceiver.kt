package com.andrax.ai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.andrax.ai.ai.AIInferenceService
import com.andrax.ai.termux.TermuxExecutorService

class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED -> {
                Log.i(TAG, "Boot completed, initializing services")
                
                // Initialize AI service
                AIInferenceService.initialize(context)
                
                // Initialize Termux service
                TermuxExecutorService.initialize(context)
                
                // Auto-start AI if enabled
                checkAutoStart(context)
            }
        }
    }

    private fun checkAutoStart(context: Context) {
        val dataStore = AndraxAIApplication.provideDataStore(context)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val autoStart = dataStore.data
                    .map { preferences -> preferences[AndraxAIApplication.KEY_AUTO_START_AI] ?: false }
                    .first()
                if (autoStart) {
                    // Start AI inference service in foreground
                    val serviceIntent = Intent(context, AIInferenceService::class.java)
                    context.startForegroundService(serviceIntent)
                }
            } catch (error: Exception) {
                Log.e(TAG, "Error checking auto-start", error)
            }
        }
    }
}