package com.example.game

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import kotlin.math.abs

/**
 * Shared API-24+-compatible cinema color grading engine combining saturation,
 * contrast/vibrance, and subtle warmth boost so Settings presets visibly
 * transform the live HD ocean world.
 */
object ColorFilterHelper {

    data class ColorPreset(
        val id: String,
        val label: String,
        val saturation: Float,
        val vibrance: Float
    )

    val presets: List<ColorPreset> = listOf(
        ColorPreset("NATURAL", "NATURAL", 1.00f, 1.00f),
        ColorPreset("HD", "HD VIVO", 1.38f, 1.12f),
        ColorPreset("ULTRA", "ULTRA", 1.85f, 1.24f)
    )

    fun nextPreset(currentSat: Float): ColorPreset {
        return when {
            currentSat < 1.18f -> presets[1]
            currentSat < 1.62f -> presets[2]
            else -> presets[0]
        }
    }

    fun activePresetLabel(currentSat: Float): String = when {
        currentSat < 1.18f -> "NATURAL"
        currentSat < 1.62f -> "HD VIVO"
        else -> "ULTRA"
    }

    fun buildColorMatrix(saturation: Float, vibrance: Float): ColorMatrix {
        val sat = saturation.coerceIn(0.6f, 2.0f)
        val con = vibrance.coerceIn(0.85f, 1.40f)
        val satMatrix = ColorMatrix().apply { setToSaturation(sat) }
        val translate = (-0.5f * con + 0.5f) * 255f
        val conMatrix = ColorMatrix(
            floatArrayOf(
                con, 0f, 0f, 0f, translate,
                0f, con, 0f, 0f, translate,
                0f, 0f, con, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        satMatrix.timesAssign(conMatrix)
        return satMatrix
    }

    fun isNeutral(saturation: Float, vibrance: Float): Boolean =
        abs(saturation - 1f) < 0.01f && abs(vibrance - 1f) < 0.01f

    fun buildPaint(saturation: Float, vibrance: Float): Paint = Paint().apply {
        colorFilter = ColorFilter.colorMatrix(buildColorMatrix(saturation, vibrance))
    }
}
