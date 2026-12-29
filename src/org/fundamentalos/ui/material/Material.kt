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
 * contrast * (luma + saturation * (c - luma)) + add, with a layer of white on top.
 *
 * Use one of the presets; a new one belongs here and not in an app.
 */
data class Material(
    val contrast: Float,
    val saturation: Float,
    val add: Float,
    /** Opacity of the white layer. */
    val white: Float = 0f,
    /** Upper limit of the wallpaper's luma; brighter parts are compressed below it. */
    val cap: Float = 1f,
    /** Added on dark wallpapers only. */
    val lift: Float = 0f,
    /** Standard deviation of the blur in dp. */
    val sigma: Float = 10f,
    /** Colour of symbols and text on a surface of this material. */
    val ink: Color = Color.White,
    /** What it turns into on the always-on display. */
    val doze: Color = Color(0xff1c1c1c),
) {
    companion object {
        /** Bright, colourful: the clock, text and symbols right on the wallpaper. Measured from iPhone screenshots. */
        val Text = Material(.64f, 1.89f, 152 / 255f, lift = 20 / 255f, doze = Color(0xffc8c8c8))
        /** Milky white with a tint: what can be touched, such as buttons and the fingerprint sensor. Symbols on it are dark. */
        val Control = Material(.75f, 4.2f, 175 / 255f, white = .6f, cap = .34f, ink = Color(0xff14181a))
        /** Dark: a full page or a tile behind white text. */
        val Page = Material(.75f, 1.6f, 36 / 255f, cap = .40f)

        // Apple's "Regular" of iOS 18, from its Figma library. Its two layers come down to one step here, because the
        // result always stays on one side of the blend modes' bends:
        // #B3B3B3 at 82 %, then colour dodge with #383838 = c * .18 * 1.281 + .702 * .82 * 1.281
        /** A panel in the light theme, behind dark text. */
        val RegularLight = Material(.2307f, 1f, .7376f, sigma = 25f, ink = Color.Black)
        // #252525 at 82 %, then overlay with #8C8C8C = c * .18 * 1.098 + .145 * .82 * 1.098
        /** A panel in the dark theme, behind white text. */
        val RegularDark = Material(.1977f, 1f, .1307f, sigma = 25f)

        val presets = listOf(Text, Control, Page, RegularLight, RegularDark)
    }
}
