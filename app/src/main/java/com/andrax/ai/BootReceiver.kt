package com.andrax.ai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.flow.asPublisher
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
        Single.fromPublisher(dataStore.data.asPublisher())
            .map { preferences -> preferences[AndraxAIApplication.KEY_AUTO_START_AI] ?: false }
            .firstOrError()
            .subscribeOn(Schedulers.io())
            .subscribe({ autoStart ->
                if (autoStart) {
                    // Start AI inference service in foreground
                    val serviceIntent = Intent(context, AIInferenceService::class.java)
                    context.startForegroundService(serviceIntent)
                }
            }, { error ->
                Log.e(TAG, "Error checking auto-start", error)
            })
    }
}