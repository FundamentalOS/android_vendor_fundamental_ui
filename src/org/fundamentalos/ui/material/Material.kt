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

import androidx.compose.ui.graphics.Color

/**
 * What a surface or a text is made of: the blurred wallpaper, recoloured as
 * contrast * (luma + saturation * (c - luma)) + add.
 *
 * The presets are roles: choose by what something is for, not by how it looks. A new one belongs here and not in an app.
 */
data class Material(
    val contrast: Float,
    val add: Float,
    /** Standard deviation of the blur in dp. */
    val sigma: Float,
    val saturation: Float = 1f,
    /** Up to this luma of the wallpaper nothing changes; brighter parts are compressed below [cap]. */
    val knee: Float = 1f,
    val cap: Float = 1f,
    /** Colour of text on a surface of this material. */
    val ink: Color = Color.White,
    /** What it is where there is no wallpaper. */
    val plain: Color = Color(0xff2c2c2c),
    /** What it turns into on the always-on display. */
    val doze: Color = Color(0xff1c1c1c),
    /** On a panel, everything is made of the panel's ink instead, with this opacity. */
    val onPanel: Float = 1f,
) {
    companion object {
        /** What the system's scrim leaves of the wallpaper, whose blurred picture is made without it. */
        private const val SEEN = .8f

        // Except for the last two, they are layers of the design, brought down to one step: c * (1 - opacity) + colour * opacity, then
        // colour dodge, which divides by 1 - its colour. They lie on the wallpaper as it is seen.

        /** What is read first, on the wallpaper and on surfaces: text and symbols. Nearly white. */
        // #999999 at 80 %, dodge with #707070
        val Primary = Material(.3566f * SEEN, .8559f, 20f, plain = Color.White, doze = Color(0xffc8c8c8))
        /** Above everything else: the hands of a clock. White that lets a tenth of the wallpaper through. */
        val Bright = Material(.1f * SEEN, .9f, 20f, plain = Color.White, doze = Color(0xffc8c8c8))
        /** What only accompanies it, such as the weekday beside the date or the second hand. Not for small text on its own. */
        // #C8C8C8 at 60 %, dodge with #2D2D2D
        val Secondary = Material(.4857f * SEEN, .5714f, 20f, plain = Color(0xffb4b4b4), doze = Color(0xff8c8c8c), onPanel = .6f)
        /** Behind symbols, a little brighter than the wallpaper. Text needs [SurfaceDim]. */
        // #0D0D0D at 50 %, dodge with #8C8C8C. The knee is ours: on a bright wallpaper the symbols would be white on white.
        val Surface = Material(1.1087f * SEEN, .0565f, 20f, knee = .42f / SEEN, cap = .56f / SEEN, onPanel = .155f)
        /** Darker than the wallpaper: the corner buttons, and whatever has text on it. */
        // Black at 26 %. The knee is ours.
        val SurfaceDim = Material(.74f * SEEN, 0f, 34f, knee = .5f / SEEN, cap = .62f / SEEN, onPanel = .155f)

        // Apple's "Regular" of iOS 18, from its Figma library, brought down to one step as well:
        // #B3B3B3 at 82 %, then colour dodge with #383838 = c * .18 * 1.281 + .702 * .82 * 1.281
        /** A panel in the light theme, behind dark text. */
        val PanelLight = Material(.2307f, .7376f, 25f, ink = Color.Black, plain = Color.White)
        // #252525 at 82 %, then overlay with #8C8C8C = c * .18 * 1.098 + .145 * .82 * 1.098
        /** A panel in the dark theme, behind white text. */
        val PanelDark = Material(.1977f, .1307f, 25f)

        val presets = listOf(Primary, Bright, Secondary, Surface, SurfaceDim, PanelLight, PanelDark)
    }
}
