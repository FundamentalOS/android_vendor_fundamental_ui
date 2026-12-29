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

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.fundamentalos.ui.foundation.drawContinuous

private val THUMB = 40.dp

/** Chooses how bold something is: the line gets thicker to the right, as what it changes does. For panels. */
@Composable
fun WeightSlider(value: Int, range: IntRange, label: String, modifier: Modifier = Modifier, onChange: (Int) -> Unit) {
    val colors = LocalPanelColors.current
    val view = LocalView.current
    val now by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    Canvas(modifier.fillMaxWidth().height(44.dp).semantics {
        contentDescription = label
        progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), range.first.toFloat()..range.last.toFloat())
        setProgress { change(it.roundToInt().coerceIn(range)); true }
    }.pointerInput(range) {
        fun to(x: Float) {
            val half = THUMB.toPx() / 2
            val part = ((x - half) / (size.width - 2 * half)).coerceIn(0f, 1f)
            val new = (range.first + part * (range.last - range.first)).roundToInt()
            if (new == now) return
            if (new / 100 != now / 100) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            change(new)
        }
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            to(down.position.x)
            horizontalDrag(down.id) { it.consume(); to(it.position.x) }
        }
    }) {
        val thin = 2.dp.toPx()
        val thick = 7.dp.toPx()
        val y = center.y
        drawPath(Path().apply {
            arcTo(Rect(Offset(thin, y), thin), 90f, 180f, true)
            arcTo(Rect(Offset(size.width - thick, y), thick), -90f, 180f, false)
            close()
        }, colors.tile)
        val w = THUMB.toPx()
        val h = 26.dp.toPx()
        val part = (value.coerceIn(range) - range.first) / (range.last - range.first).toFloat()
        drawContinuous(SolidColor(colors.ink), Offset(part * (size.width - w), y - h / 2), Size(w, h), h / 2)
    }
}
