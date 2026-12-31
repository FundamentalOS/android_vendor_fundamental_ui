/*
 * Copyright (C) 2026 FundamentalOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.fundamentalos.ui.material

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * What the material takes its colours from. All of it is read while drawing and may be snapshot state, so a
 * wallpaper that moves redraws what is made of the material and lays nothing out again. A changed picture has to
 * be a new [ImageBitmap].
 */
@Stable
interface Backdrop {
    /** Opacity of the black over the top of the wallpaper; it fades out towards the bottom. */
    val dim: Float
    /** Only blurred: the always-on display shows this, as the system does. */
    val soft: ImageBitmap
    /** Opacity of the black over it: as much as the system's, and more the brighter the wallpaper is. */
    val dozeScrim: Float
    /** Mean luminance behind the clock. */
    val behind: Float

    /** The blurred wallpaper in the colours of [m]. It covers the same part of the screen as the whole wallpaper. */
    fun blurred(m: Material): ImageBitmap

    /**
     * [color] as it is where it stands out behind the clock, otherwise deeper, with the same hue. Only on
     * a wallpaper that is too dark for that it gets lighter.
     */
    fun readable(color: Color): Color {
        fun contrast(c: Color) = c.luminance().let { (max(it, behind) + .05f) / (min(it, behind) + .05f) }
        if (contrast(color) >= CONTRAST) return color
        val lab = color.convert(ColorSpaces.Oklab)
        val deeper = (behind + .05f) / CONTRAST - .05f > .02f
        fun at(t: Float) = (if (deeper) Color(lab.red * (1 - t), lab.green * (1 - t), lab.blue * (1 - t), 1f, ColorSpaces.Oklab)
            else Color(lab.red + (1 - lab.red) * t, lab.green * (1 - t), lab.blue * (1 - t), 1f, ColorSpaces.Oklab)).convert(ColorSpaces.Srgb)
        fun enough(c: Color) = contrast(c) >= CONTRAST && (c.luminance() < behind) == deeper
        var lo = 0f
        var hi = 1f
        repeat(12) { val t = (lo + hi) / 2; if (enough(at(t))) hi = t else lo = t }
        return at(hi)
    }

    companion object {
        /** Where the black over the top ends, as a fraction of the height. */
        const val DIM_END = .86f
        /** The part of the screen that counts as behind the clock, as fractions of the height. */
        const val BEHIND_TOP = .10f
        const val BEHIND_BOTTOM = .36f
        /** The always-on display's wallpaper is not brighter than this on average. */
        private const val DOZE_LUMA = .2
        /** Large digits need less than text. */
        private const val CONTRAST = 2f

        /**
         * [dim] for a mean luminance behind the clock, measured without it.
         * Two iPhone screenshots: 4 % for a luminance of 0.19 behind the clock, 11 % for 0.75.
         */
        fun dimFor(luminance: Double): Float = (.04 + (luminance - .19) * .121).coerceIn(.0, .14).toFloat()

        /** [dozeScrim] for a mean luma of the whole wallpaper. */
        fun dozeScrimFor(luma: Double): Float = (1 - DOZE_LUMA / luma).coerceIn(.4, .85).toFloat()

        /** A channel of an sRGB colour as linear light. */
        fun linear(v: Float): Double = if (v <= .04045f) v / 12.92 else ((v + .055) / 1.055).pow(2.4)
    }
}

/** Where the backdrop is on screen. Elements look up their part of it, also in a scaled preview. */
@Stable
class BackdropState(
    val backdrop: Backdrop?,
    /** The ink of the panel around: everything is made of it when there is no backdrop. Null: [Material.plain]. */
    private val ink: Color? = null,
) {
    var coordinates: LayoutCoordinates? by mutableStateOf(null)
    /** 1 on the always-on display. */
    var doze: () -> Float = { 0f }
    /** Whether the always-on display shows the wallpaper; without it the material turns grey. */
    var dozeWallpaper by mutableStateOf(false)
    /** The user's own colour in place of [Material.Primary]. Asked for while drawing, because it may follow the wallpaper. */
    var tint: () -> Color? by mutableStateOf({ null })
    /** The same on a black screen, where nothing has to stand out from a wallpaper. */
    var dozeTint: Color? by mutableStateOf(null)

    /** What [m] is where there is no backdrop. */
    fun plain(m: Material): Color = ink?.copy(alpha = m.onPanel) ?: m.plain
}

val LocalBackdrop = staticCompositionLocalOf { BackdropState(null) }
