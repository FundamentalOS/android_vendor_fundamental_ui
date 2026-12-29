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

package org.fundamentalos.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The part of a gauge that is not reached. */
private const val REST = .35f

/** Clockwise from the top. [value] is from 0 to 1. */
@Composable
fun Ring(value: Float, modifier: Modifier = Modifier, stroke: Dp = 4.5.dp, color: Color = Color.White) = Canvas(modifier) {
    val w = stroke.toPx()
    val o = Offset(w / 2, w / 2)
    val s = Size(size.width - w, size.height - w)
    drawArc(color.copy(alpha = REST), 0f, 360f, false, o, s, style = Stroke(w))
    if (value > 0) drawArc(color, -90f, 360 * value, false, o, s, style = Stroke(w, cap = StrokeCap.Round))
}

/** [value] is from 0 to 1. */
@Composable
fun Bar(value: Float, modifier: Modifier = Modifier, color: Color = Color.White) = Canvas(modifier) {
    val r = CornerRadius(size.height / 2)
    drawRoundRect(color.copy(alpha = REST), cornerRadius = r)
    if (value > 0) drawRoundRect(color, size = Size(maxOf(size.height, size.width * value), size.height), cornerRadius = r)
}
