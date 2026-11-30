package com.mistrealm.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MistLight = lightColorScheme(
    primary = Color(0xFF76618F), onPrimary = Color.White,
    primaryContainer = Color(0xFFE9DDF4), onPrimaryContainer = Color(0xFF2A1B3D),
    secondary = Color(0xFF68758F), secondaryContainer = Color(0xFFE1E7F2),
    background = Color(0xFFF8F6FA), surface = Color(0xFFFFFDFF),
    surfaceVariant = Color(0xFFF0ECF4), onSurface = Color(0xFF292631),
    onSurfaceVariant = Color(0xFF6F6A78), outline = Color(0xFF8B8493),
    outlineVariant = Color(0xFFE5DFEA)
)
private val MistDark = darkColorScheme(
    primary = Color(0xFFD0B9EB), onPrimary = Color(0xFF38264D),
    primaryContainer = Color(0xFF514064), onPrimaryContainer = Color(0xFFEEDFFF),
    secondary = Color(0xFFBAC6DF), secondaryContainer = Color(0xFF3D485E),
    background = Color(0xFF17151D), surface = Color(0xFF211E29),
    surfaceVariant = Color(0xFF302B38), onSurface = Color(0xFFEAE5EF),
    onSurfaceVariant = Color(0xFFC4BBCD), outline = Color(0xFF8E8598),
    outlineVariant = Color(0xFF403A49)
)

@Composable
fun MistRealmTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) MistDark else MistLight, content = content)
}
