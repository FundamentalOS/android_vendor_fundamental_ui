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

package org.fundamentalos.ui.icon

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser

@Composable
fun GlyphIcon(glyph: Glyph, modifier: Modifier = Modifier, color: Color = Color.White, stroke: Float = 1.5f) =
    LineIcon(remember(glyph) { glyph.paths.toList() }, modifier, color, stroke)

/** SVG paths on a 24 x 24 grid, as in [Glyph]. */
@Composable
fun LineIcon(lines: List<String>, modifier: Modifier = Modifier, color: Color = Color.White, stroke: Float = 1.5f) {
    val paths = remember(lines) {
        lines.map { it.startsWith("!") to PathParser().parsePathString(it.removePrefix("!")).toPath() }
    }
    Canvas(modifier) {
        val s = size.minDimension / 24
        drawContext.transform.translate((size.width - 24 * s) / 2, (size.height - 24 * s) / 2)
        drawContext.transform.scale(s, s, Offset.Zero)
        for ((fill, p) in paths) {
            if (fill) drawPath(p, color)
            else drawPath(p, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
