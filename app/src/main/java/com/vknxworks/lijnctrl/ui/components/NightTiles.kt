package com.vknxworks.lijnctrl.ui.components

import android.graphics.ColorFilter
import android.graphics.ColorMatrixColorFilter

/**
 * Night colours for the (light) OpenStreetMap tiles: light becomes dark and dark becomes light, but every
 * colour keeps its hue, so water stays blue, woods green and motorways red. A plain inversion of the tiles
 * turns water orange and woods purple.
 *
 * Each channel c becomes c + 255 - 2 × luminance: white ↔ black, and a colour is mirrored around its own
 * brightness instead of around mid-grey per channel.
 */
object NightTiles {
    private const val LR = 0.2126f
    private const val LG = 0.7152f
    private const val LB = 0.0722f

    /** The 4×5 colour matrix (rows R, G, B, A), as [android.graphics.ColorMatrix] takes it. */
    val MATRIX: FloatArray = floatArrayOf(
        1 - 2 * LR, -2 * LG, -2 * LB, 0f, 255f,
        -2 * LR, 1 - 2 * LG, -2 * LB, 0f, 255f,
        -2 * LR, -2 * LG, 1 - 2 * LB, 0f, 255f,
        0f, 0f, 0f, 1f, 0f,
    )

    /** What [MATRIX] makes of an opaque 0xRRGGBB colour (each channel clamped, as the filter does). */
    fun apply(rgb: Int): Int {
        val c = floatArrayOf(((rgb shr 16) and 0xFF).toFloat(), ((rgb shr 8) and 0xFF).toFloat(), (rgb and 0xFF).toFloat())
        fun row(i: Int): Int {
            val o = i * 5
            return (MATRIX[o] * c[0] + MATRIX[o + 1] * c[1] + MATRIX[o + 2] * c[2] + MATRIX[o + 4]).toInt().coerceIn(0, 255)
        }
        return (row(0) shl 16) or (row(1) shl 8) or row(2)
    }

    /** The filter for osmdroid's tiles overlay in a dark theme. */
    val filter: ColorFilter by lazy { ColorMatrixColorFilter(MATRIX) }
}
