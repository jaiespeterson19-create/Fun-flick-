package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix

object FunFlickFilters {
    val availableFilters = listOf(
        "Vibrant",
        "Tokyo Neon",
        "Cyberpunk",
        "Film Noir",
        "Sunset Gold",
        "Glitch VHS"
    )

    fun colorFilterFor(filterName: String): ColorFilter? {
        return when (filterName) {
            "Tokyo Neon" -> {
                val matrix = ColorMatrix(
                    floatArrayOf(
                        1.15f, 0f, 0.12f, 0f, 0f,
                        0f, 0.92f, 0.18f, 0f, 0f,
                        0.15f, 0.1f, 1.35f, 0f, 12f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(matrix)
            }
            "Cyberpunk" -> {
                val matrix = ColorMatrix(
                    floatArrayOf(
                        1.25f, 0f, 0.2f, 0f, 8f,
                        0f, 1.1f, 0.1f, 0f, 0f,
                        0.2f, 0.25f, 1.3f, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(matrix)
            }
            "Film Noir" -> {
                val matrix = ColorMatrix().apply { setToSaturation(0f) }
                ColorFilter.colorMatrix(matrix)
            }
            "Sunset Gold" -> {
                val matrix = ColorMatrix(
                    floatArrayOf(
                        1.28f, 0.08f, 0f, 0f, 12f,
                        0.05f, 1.08f, 0f, 0f, 6f,
                        0f, 0f, 0.82f, 0f, -8f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(matrix)
            }
            "Glitch VHS" -> {
                val matrix = ColorMatrix(
                    floatArrayOf(
                        1.2f, 0.1f, 0f, 0f, -5f,
                        0f, 0.95f, 0.1f, 0f, 4f,
                        0.15f, 0f, 1.25f, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                ColorFilter.colorMatrix(matrix)
            }
            else -> null
        }
    }

    fun tintOverlayFor(filterName: String): Color {
        return when (filterName) {
            "Tokyo Neon" -> Color(0xFF9D00FF).copy(alpha = 0.14f)
            "Cyberpunk" -> Color(0xFF00F0FF).copy(alpha = 0.12f)
            "Film Noir" -> Color(0xFF000000).copy(alpha = 0.18f)
            "Sunset Gold" -> Color(0xFFFF8C00).copy(alpha = 0.14f)
            "Glitch VHS" -> Color(0xFFFE2C55).copy(alpha = 0.10f)
            else -> Color.Transparent
        }
    }
}
