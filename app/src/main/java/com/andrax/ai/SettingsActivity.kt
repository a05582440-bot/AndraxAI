package com.andrax.ai

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cpu
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andrax.ai.ai.ModelManager
import com.andrax.ai.ui.theme.AndraxAI
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class SettingsActivity : ComponentActivity() {

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndraxAI {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }

    private fun enableEdgeToEdge() {
        window.setStatusBarColor(Color.TRANSPARENT)
        window.setNavigationBarColor(Color.TRANSPARENT)
    }
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val ollamaUrl by viewModel.ollamaUrl.collectAsStateWithLifecycle()
    val autoStart by viewModel.autoStart.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    
    val downloadedModels = remember { mutableStateOf<List<ModelManager.ModelInfo>>(emptyList()) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات") },
                navigationIcon = {
                    IconButton(onClick = { finish() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // AI Model Section
            SettingsSection(title = "نموذج الذكاء الاصطناعي", icon = Icons.Filled.Cpu) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModelManager.AVAILABLE_MODELS.forEach { model ->
                        val isDownloaded = ModelManager.isModelDownloaded(LocalContext.current, model.id)
                        val isSelected = selectedModel == model.id
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.selectModel(model.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surfaceContainer
                            )
                        ) {
                            ListItem(
                                headContent = {
                                    if (isDownloaded) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "مثبت", tint = MaterialTheme.colorScheme.success)
                                    } else {
                                        Icon(Icons.Default.Download, contentDescription = "تحميل", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                leadingContent = {
                                    RadioButton(selected = isSelected, onClick = { viewModel.selectModel(model.id) })
                                },
                                headlineContent = { Text(model.name, style = MaterialTheme.typography.titleMedium) },
                                supportingContent = { Text(model.description, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }
                }
            }
            
            // Ollama URL
            SettingsSection(title = "خادم Ollama", icon = Icons.Filled.Info) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        value = ollamaUrl,
                        onValueChange = { viewModel.setOllamaUrl(it) },
                        label = { Text("عنوان URL") },
                        placeholder = { Text("http://localhost:11434") },
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        singleLine = true
                    )
                }
            }
            
            // General Settings
            SettingsSection(title = "عام", icon = Icons.Filled.Palette) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsRow(
                        title = "التشغيل التلقائي",
                        subtitle = "بدء المساعد عند إقلاع الهاتف",
                        trailing = { Switch(checked = autoStart, onCheckedChange = { viewModel.setAutoStart(it) }) }
                    )
                    SettingsRow(
                        title = "السمة",
                        subtitle = "نظام / فاتح / داكن",
                        trailing = {
                            // Theme selector dropdown
                        }
                    )
                    SettingsRow(
                        title = "مساحة التخزين",
                        subtitle = "إدارة النماذج والسجلات",
                        trailing = { Icon(Icons.Default.Storage, contentDescription = "تخزين") },
                        onClick = { /* Navigate to storage management */ }
                    )
                }
            }
            
            // About
            SettingsSection(title = "حول", icon = Icons.Filled.Info) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("AndraxAI v1.0.0", style = MaterialTheme.typography.titleMedium)
                        Text("منصة اختبار اختراق ذكية للأندرويد", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("مبني بـ ❤️ لمجتمع الأمن السيبراني العربي", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Card(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            trailing()
        }
    }
}