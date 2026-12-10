package com.andrax.ai.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkAndraxColors = darkColorScheme(
    primary = Color(0xFF00D4AA),
    primaryContainer = Color(0xFF004D3D),
    onPrimary = Color.Black,
    onPrimaryContainer = Color.White,
    
    secondary = Color(0xFF1A1A2E),
    secondaryContainer = Color(0xFF252540),
    onSecondary = Color.White,
    onSecondaryContainer = Color.White,
    
    tertiary = Color(0xFFFF6B6B),
    tertiaryContainer = Color(0xFF4D2020),
    onTertiary = Color.White,
    onTertiaryContainer = Color.White,
    
    background = Color(0xFF0F0F1A),
    onBackground = Color.White,
    
    surface = Color(0xFF1A1A2E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF252540),
    onSurfaceVariant = Color(0xFFB0B0C8),
    
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF4D2020),
    onErrorContainer = Color.White,
    
    outline = Color(0xFF3D3D5C),
    outlineVariant = Color(0xFF2D2D4A),
    
    inverseSurface = Color(0xFFE8E8F0),
    inverseOnSurface = Color(0xFF1A1A2E),
    inversePrimary = Color(0xFF00A888),
    
    surfaceTint = Color(0xFF00D4AA)
)

private val LightAndraxColors = lightColorScheme(
    primary = Color(0xFF00A888),
    primaryContainer = Color(0xFF40E0C0),
    onPrimary = Color.White,
    onPrimaryContainer = Color.Black,
    
    secondary = Color(0xFF1A1A2E),
    secondaryContainer = Color(0xFFD0D0E0),
    onSecondary = Color.White,
    onSecondaryContainer = Color.Black,
    
    tertiary = Color(0xFFCC0000),
    tertiaryContainer = Color(0xFFFFDADA),
    onTertiary = Color.White,
    onTertiaryContainer = Color.Black,
    
    background = Color(0xFFF8F8FC),
    onBackground = Color(0xFF1A1A2E),
    
    surface = Color.White,
    onSurface = Color(0xFF1A1A2E),
    surfaceVariant = Color(0xFFE0E0EC),
    onSurfaceVariant = Color(0xFF3D3D5C),
    
    error = Color(0xFFCC0000),
    onError = Color.White,
    errorContainer = Color(0xFFFFDADA),
    onErrorContainer = Color(0xFF3D0000),
    
    outline = Color(0xFF707090),
    outlineVariant = Color(0xFFC0C0D8),
    
    inverseSurface = Color(0xFF1A1A2E),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFF40E0C0),
    
    surfaceTint = Color(0xFF00A888)
)

@Composable
fun andraxColorScheme(isDark: Boolean) = if (isDark) DarkAndraxColors else LightAndraxColors