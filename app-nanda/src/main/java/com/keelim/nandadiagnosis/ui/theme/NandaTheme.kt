package com.keelim.nandadiagnosis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val NandaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF60E0DF),
    onPrimary = Color(0xFF002E33),
    primaryContainer = Color(0xFF123F49),
    onPrimaryContainer = Color(0xFFC2F7F5),
    secondary = Color(0xFFFFCE79),
    onSecondary = Color(0xFF392500),
    secondaryContainer = Color(0xFF18414E),
    onSecondaryContainer = Color(0xFFB7F6F4),
    tertiary = Color(0xFFBBB4FF),
    onTertiary = Color(0xFF241F4A),
    background = Color(0xFF071625),
    onBackground = Color(0xFFF3F8FD),
    surface = Color(0xFF102437),
    onSurface = Color(0xFFF3F8FD),
    surfaceVariant = Color(0xFF1B3549),
    onSurfaceVariant = Color(0xFFAFC4D5),
    surfaceContainerLowest = Color(0xFF071625),
    surfaceContainerLow = Color(0xFF0C1E30),
    surfaceContainer = Color(0xFF102437),
    surfaceContainerHigh = Color(0xFF152D41),
    surfaceContainerHighest = Color(0xFF1B3549),
    outline = Color(0xFF68879C),
    outlineVariant = Color(0xFF284155),
    error = Color(0xFFFFA49A),
    onError = Color(0xFF3B0805),
)

private val NandaTypography = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun NandaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NandaDarkColorScheme, typography = NandaTypography, content = content)
}
