package com.example.finalproject.ui.theme

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object GlassStyles {
    //ACENTOS Y ESTADOS
    val CyanAccent = Color(0xFF2EE6D6)
    val MintTint = Color(0xFFCCFBF1)
    val ErrorRed = Color(0xFFFF6B6B)
    val DeleteCoral = Color(0xFFFF6B5E)
    val MintBorder = Color(0x80CCFBF1)

    //TEXTOS Y ICONOS
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
    val PlaceholderIconTint = Color(0xFF64748B)
    val DarkText = Color(0xFF0B1922)
    val CheckmarkDark = Color(0xFF0F172A)
    val ImportButtonText = Color(0xFF99F6E4)

    //SUPERFICIES OSCURAS Y BOTONES SECUNDARIOS
    val DarkSurface = Color(0xE6151C28)
    val ThumbnailSurface = Color(0xFF151C28)
    val InputSurface = Color(0xCC1B2230)
    val InputSurfaceUnfocused = Color(0xB31B2230)
    val DropdownSurface = Color(0xFF1E293B)
    val SearchPopupSurface = Color(0xE61E293B)
    val SelectedChipSurface = Color(0x4D14B8A6)
    val ImportButtonSurface = Color(0x66152230)
    val ExportButtonSurface = Color(0x80334155)

    val CounterDecreaseSurface = Color(0x5964748B)
    val SecondaryButtonSurface = Color(0x80262F3F)
    val ImportButtonBorder = Color(0x805EEAD4)

    val Background = Brush.verticalGradient(
        colors = listOf(
            Color(0x99525E70),
            Color(0xB327303F)
        )
    )

    val tealGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF3BF0E4),
            Color(0xFF0D9488)
        )
    )

    val Border = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.50f),
            Color.White.copy(alpha = 0.18f)
        )
    )

    val imageBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xCC242E3F),
            Color(0xE6121824)
        )
    )

    val AddBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF155E63).copy(alpha = 0.60f),
            Color(0xFF0E3A40).copy(alpha = 0.70f)
        )
    )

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
    fun searchColors(): TextFieldColors =
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SearchFocused,
            unfocusedContainerColor = SearchUnfocused,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedPlaceholderColor = TextSecondary,
            unfocusedPlaceholderColor = TextMuted,
            focusedBorderColor = CyanAccent,
            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
            cursorColor = CyanAccent
        )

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