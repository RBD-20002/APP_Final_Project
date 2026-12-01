package com.example.finalproject.ui.theme

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object GlassStyles {
    val CyanAccent = Color(0xFF2EE6D6)
    val MintTint = Color(0xFFCCFBF1)
    val ErrorRed = Color(0xFFFF6B6B)
    val DeleteCoral = Color(0xFFFF6B5E)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
    val DarkText = Color(0xFF0B1922)
    val DarkSurface = Color(0xE6151C28)
    val InputSurface = Color(0xCC1B2230)
    val InputSurfaceUnfocused = Color(0xB31B2230)
    val DropdownSurface = Color(0xFF1E293B)

    val Background = Brush.verticalGradient(
        colors = listOf(
            Color(0x99525E70),
            Color(0xB327303F)
        )
    )

    val Border = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.50f),
            Color.White.copy(alpha = 0.18f)
        )
    )

    val AddBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF155E63).copy(alpha = 0.60f),
            Color(0xFF0E3A40).copy(alpha = 0.70f)
        )
    )

    // Degradados de acción
    val PrimaryButtonGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF3BF0E4),
            Color(0xFF00A9A5)
        )
    )

    val TealActionGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF3BF0E4),
            Color(0xFF0D9488)
        )
    )

    val TealGlassGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0x593BF0E4),
            Color(0x400D9488)
        )
    )

    val SearchFocused = Color(0xB327303F)
    val SearchUnfocused = Color(0x993B4758)

    @Composable
    fun inputColors(readOnly: Boolean = false): TextFieldColors =
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (readOnly) DarkSurface else InputSurface,
            unfocusedContainerColor = if (readOnly) DarkSurface else InputSurfaceUnfocused,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedPlaceholderColor = TextMuted,
            unfocusedPlaceholderColor = TextMuted,
            focusedBorderColor = if (readOnly) Color.White.copy(alpha = 0.12f) else CyanAccent,
            unfocusedBorderColor = if (readOnly) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.28f),
            focusedTrailingIconColor = CyanAccent,
            unfocusedTrailingIconColor = TextMuted,
            cursorColor = CyanAccent
        )
}