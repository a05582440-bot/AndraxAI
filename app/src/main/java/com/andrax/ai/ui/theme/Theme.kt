package com.andrax.ai.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import com.andrax.ai.ui.theme.AndraxTypography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
fun AndraxAI(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = andraxColorScheme(darkTheme)
    val typography = Typography.Default
    
    val view = LocalView.current
    val context = LocalContext.current
    
    // Edge-to-edge setup
    SideEffect {
        val activity = (context as? Activity) ?: return@SideEffect
        val window = activity.window
        
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        val controller = WindowInsetsControllerCompat(window, view)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
        
        window.statusBarColor = Color.Transparent
        window.navigationBarColor = Color.Transparent
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AndraxTypography,
        content = content
    )
}

fun isSystemInDarkTheme(): Boolean {
    // This will be overridden by the actual composition local
    return false
}