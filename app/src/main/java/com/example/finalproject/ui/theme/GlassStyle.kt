package com.example.finalproject.ui.theme

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object GlassStyles {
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

    val SearchFocused = Color(0xB327303F)
    val SearchUnfocused = Color(0x993B4758)

    @Composable
    fun inputColors(readOnly: Boolean = false): TextFieldColors =
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (readOnly) Color(0xE6151C28) else Color(0xCC1B2230),
            unfocusedContainerColor = if (readOnly) Color(0xE6151C28) else Color(0xB31B2230),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedPlaceholderColor = Color(0xFF94A3B8),
            unfocusedPlaceholderColor = Color(0xFF94A3B8),
            focusedBorderColor = if (readOnly) Color.White.copy(alpha = 0.12f) else Color(0xFF2EE6D6),
            unfocusedBorderColor = if (readOnly) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.28f),
            focusedTrailingIconColor = Color(0xFF2EE6D6),
            unfocusedTrailingIconColor = Color(0xFF94A3B8),
            cursorColor = Color(0xFF2EE6D6)
        )
}