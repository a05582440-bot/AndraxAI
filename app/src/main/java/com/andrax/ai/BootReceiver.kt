package com.andrax.ai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.andrax.ai.ai.AIInferenceService
import com.andrax.ai.termux.TermuxExecutorService

class BootReceiver : BroadcastReceiver() {

    private const val TAG = "BootReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_QUICKBOOT_POWERON -> {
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
        dataStore.data
            .map { it[AndraxAIApplication.KEY_AUTO_START_AI] ?: false }
            .firstOrNull()
            .subscribeOn(io.reactivex.rxjava3.schedulers.Schedulers.io())
            .subscribe { autoStart ->
                if (autoStart) {
                    // Start AI inference service in foreground
                    val serviceIntent = Intent(context, AIInferenceService::class.java)
                    context.startForegroundService(serviceIntent)
                }
            }
    }
}