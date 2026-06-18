package com.example.project.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    val Primary = Color(0xFF6366F1)
    val PrimaryLight = Color(0xFF818CF8)
    val Accent = Color(0xFFEC4899)
    val Background = Color(0xFFF8FAFC)
    val CardBg = Color(0xFFFFFFFF)
    val TextDark = Color(0xFF1E293B)
    val TextGray = Color(0xFF64748B)
    val TextLight = Color(0xFF94A3B8)
    val Success = Color(0xFF10B981)
    val Warning = Color(0xFFF59E0B)
    val Info = Color(0xFF3B82F6)
}

fun skyGradient(iconCode: String): Brush {
    val (top, bottom) = when {
        iconCode.startsWith("01") -> Pair(Color(0xFF60A5FA), Color(0xFFDBEAFE))
        iconCode.startsWith("02") -> Pair(Color(0xFF7DD3FC), Color(0xFFE0F2FE))
        iconCode.startsWith("03") || iconCode.startsWith("04") ->
            Pair(Color(0xFF94A3B8), Color(0xFFE2E8F0))
        iconCode.startsWith("09") || iconCode.startsWith("10") ->
            Pair(Color(0xFF64748B), Color(0xFFCBD5E1))
        iconCode.startsWith("11") -> Pair(Color(0xFF475569), Color(0xFF94A3B8))
        iconCode.startsWith("13") -> Pair(Color(0xFFE0E7FF), Color(0xFFF1F5F9))
        iconCode.startsWith("50") -> Pair(Color(0xFFCBD5E1), Color(0xFFE2E8F0))
        else -> Pair(Color(0xFF818CF8), Color(0xFFE0E7FF))
    }
    return Brush.verticalGradient(listOf(top, bottom))
}

val darkCardGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
)
