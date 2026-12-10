package com.andrax.ai.termux

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.andrax.ai.AndraxAIApplication
import com.termux.api.TermuxApi
import com.termux.api.TermuxCommand
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class TermuxExecutorService : Service() {

    companion object {
        @Volatile private var INSTANCE: TermuxExecutorService? = null
        private const val CHANNEL_ID = "termux_executor"
        private const val NOTIFICATION_ID = 1001
        private const val TAG = "TermuxExecutor"
        private const val ANDRAX_INSTALL_SCRIPT = """
            #!/bin/bash
            set -e
            echo "Installing ANDRAX tools..."
            pkg update -y && pkg upgrade -y
            pkg install -y git python3 nodejs rust curl wget
            
            # Install ANDRAX
            git clone https://github.com/AndraxLinux/Andrax.git /data/data/com.termux/files/home/Andrax
            cd /data/data/com.termux/files/home/Andrax
            chmod +x install.sh
            ./install.sh
            
            # Additional pentest tools
            pkg install -y nmap sqlmap metasploit-framework hydra john aircrack-ng
            pip3 install --upgrade pip
            pip3 install requests beautifulsoup4 lxml scapy
            
            echo "ANDRAX installation complete!"
        """.trimIndent()

        enum class Status {
            CHECKING, NOT_INSTALLED, INSTALLING, READY, ERROR
        }

        fun initialize(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        context.startService(Intent(context, TermuxExecutorService::class.java))
                    }
                }
            }
        }

        fun getInstance(): TermuxExecutorService = INSTANCE 
            ?: throw IllegalStateException("Service not started")

        fun destroy() {
            INSTANCE?.stopSelf()
            INSTANCE = null
        }
    }

    private val executor = Executors.newSingleThreadExecutor()
    private var termuxApi: TermuxApi? = null

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("تهيئة Termux..."))
        initializeTermuxApi()
    }

    private fun initializeTermuxApi() {
        executor.execute {
            try {
                termuxApi = TermuxApi.getInstance(this)
                Log.d(TAG, "Termux API initialized")
            } catch (e: Exception) {
                Log.e(TAG, "Termux API init failed", e)
            }
        }
    }

    fun checkTermuxInstallation(): Status {
        return try {
            val pm = packageManager
            val termuxInfo = pm.getPackageInfo("com.termux", 0)
            val termuxApiInfo = pm.getPackageInfo("com.termux.api", 0)
            
            if (termuxInfo != null && termuxApiInfo != null) {
                Status.READY
            } else {
                Status.NOT_INSTALLED
            }
        } catch (e: PackageManager.NameNotFoundException) {
            Status.NOT_INSTALLED
        }
    }

    fun installTermuxAndAndrax(): Boolean {
        return try {
            // Check if Termux is installed
            if (checkTermuxInstallation() != Status.READY) {
                Log.w(TAG, "Termux not installed. Please install from F-Droid or GitHub.")
                return false
            }

            // Run ANDRAX installation script
            val scriptFile = File(filesDir, "install_andrax.sh")
            scriptFile.writeText(ANDRAX_INSTALL_SCRIPT)
            scriptFile.setExecutable(true)

            val process = Runtime.getRuntime().exec(arrayOf(
                "su", "-c", "sh ${scriptFile.absolutePath}"
            ))

            val output = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val error = BufferedReader(InputStreamReader(process.errorStream)).readText()
            
            val exitCode = process.waitFor(30, TimeUnit.MINUTES)
            
            Log.d(TAG, "Install output: $output")
            if (error.isNotBlank()) Log.e(TAG, "Install error: $error")
            
            return exitCode && process.exitValue() == 0
        } catch (e: Exception) {
            Log.e(TAG, "Installation failed", e)
            false
        }
    }

    @Throws(Exception::class)
    fun executeCommand(command: String): String {
        return if (termuxApi != null) {
            // Use Termux API
            val result = termuxApi!!.executeCommand(TermuxCommand(command))
            result.output
        } else {
            // Fallback to direct shell execution
            executeShellCommand(command)
        }
    }

    private fun executeShellCommand(command: String): String {
        val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
        val output = BufferedReader(InputStreamReader(process.inputStream)).readText()
        val error = BufferedReader(InputStreamReader(process.errorStream)).readText()
        process.waitFor(5, TimeUnit.SECONDS)
        return if (error.isNotBlank()) "Error: $error\n$output" else output
    }

    fun executeAndraxTool(tool: String, args: String): String {
        val andraxTools = mapOf(
            "nmap" to "nmap",
            "sqlmap" to "sqlmap",
            "msfconsole" to "msfconsole",
            "hydra" to "hydra",
            "john" to "john",
            "aircrack-ng" to "aircrack-ng",
            "nikto" to "nikto",
            "dirb" to "dirb",
            "gobuster" to "gobuster",
            "wpscan" to "wpscan"
        )

        val binary = andraxTools[tool.lowercase()] ?: tool
        return executeCommand("$binary $args")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Termux Executor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background service for executing Termux/ANDRAX commands"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AndraxAI Termux")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        INSTANCE = null
        executor.shutdown()
        stopForeground(true)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}