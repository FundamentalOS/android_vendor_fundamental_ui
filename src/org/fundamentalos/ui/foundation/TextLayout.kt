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

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Height of Inter's capitals and figures, for a text size of 1. */
const val CAP_HEIGHT = .727f

/** Moves a line so that its baseline is [y] below the top. */
fun Modifier.baselineAt(y: Dp) = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val top = y.roundToPx() - p[LastBaseline]
    layout(p.width, y.roundToPx(), mapOf(LastBaseline to y.roundToPx())) { p.place(0, top) }
}

/** Makes a text of this [size] exactly as high as from the top of its capitals to its last baseline, so that it lines up with anything. */
fun Modifier.capitals(size: Float) = layout { measurable, c ->
    val p = measurable.measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    val cap = (size * CAP_HEIGHT).sp.toPx()
    val top = p[FirstBaseline] - cap
    val h = (p[LastBaseline] - top).roundToInt()
    layout(p.width, h) { p.place(0, -top.roundToInt()) }
}
