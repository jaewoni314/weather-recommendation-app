package com.example.project.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** 흰 바탕 + 옅은 회색 면. 색은 해(노랑)와 파랑 포인트에만 씁니다. */
object AppColors {
    val Background = Color(0xFFFFFFFF)
    val Panel = Color(0xFFF3F5F7)
    val Line = Color(0xFFE6E9ED)
    val Curve = Color(0xFFB9C6D4)
    val Ink = Color(0xFF191F28)
    val Gray = Color(0xFF5C6672)
    val Blue = Color(0xFF1F6FEB)
    val Sun = Color(0xFFFFB822)
}

// Material3 기본 색상표는 보라색 계열이라, 쓰이는 역할을 모두 직접 지정합니다.
private val WearCastColors = lightColorScheme(
    primary = AppColors.Blue,
    onPrimary = Color.White,
    primaryContainer = AppColors.Panel,
    onPrimaryContainer = AppColors.Ink,
    secondary = AppColors.Gray,
    onSecondary = Color.White,
    secondaryContainer = AppColors.Panel,
    onSecondaryContainer = AppColors.Ink,
    tertiary = AppColors.Blue,
    onTertiary = Color.White,
    tertiaryContainer = AppColors.Panel,
    onTertiaryContainer = AppColors.Ink,
    background = AppColors.Background,
    onBackground = AppColors.Ink,
    surface = AppColors.Background,
    onSurface = AppColors.Ink,
    surfaceVariant = AppColors.Panel,
    onSurfaceVariant = AppColors.Gray,
    surfaceTint = Color.White,
    outline = Color(0xFF8A949F),
    outlineVariant = AppColors.Line,
    inversePrimary = Color(0xFF9CC2F8),
    inverseSurface = AppColors.Ink,
    inverseOnSurface = Color.White,
)

@Composable
fun WearCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WearCastColors, content = content)
}
