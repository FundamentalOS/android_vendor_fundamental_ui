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

package org.fundamentalos.ui.foundation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val sans = HashMap<Pair<Float, Int>, FontFamily>()

/**
 * The font of the system, Fundamental Sans, in the given weight, with the optical size that belongs to the text size.
 *
 * Only the axis says the weight, never the style of the text: the system takes a font with axes of its own for a regular
 * one, and if it is asked for 600 or above, it draws it bolder once more.
 */
fun sans(size: Float, weight: Int): FontFamily = sans.getOrPut(size to weight) {
    FontFamily(Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight), FontVariation.opticalSizing(size.sp))))
}

fun textStyle(size: Float, weight: Int = 500, color: Color = Color.White) =
    TextStyle(color = color, fontSize = size.sp, fontFamily = sans(size, weight))
