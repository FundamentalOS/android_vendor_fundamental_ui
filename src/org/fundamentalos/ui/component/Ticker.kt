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

import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.fundamentalos.ui.foundation.baselineAt
import org.fundamentalos.ui.foundation.textStyle
import org.fundamentalos.ui.material.material

/** For a line of text that usually says one thing, and for a moment whatever else there is to say. */
@Stable
class Ticker {
    private val turn = MutatorMutex()

    var message by mutableStateOf<String?>(null)
        private set

    /** Shows [text] for [millis] and then the usual text again. A new message replaces the current one at once. */
    suspend fun show(text: String, millis: Long = 2000) = turn.mutate {
        try {
            message = text
            delay(millis)
        } finally {
            message = null
        }
    }
}

/** A line that changes its text by moving up. [baseline] is measured from the top. */
@Composable
fun TickerLine(ticker: Ticker?, usual: String, baseline: Dp, size: Float, modifier: Modifier) {
    val message = ticker?.message
    Rolling(message ?: usual, modifier.semantics { if (message != null) liveRegion = LiveRegionMode.Polite }, Alignment.TopCenter) {
        // While it fades it is cut off at its bounds, so they have to include what reaches below the baseline.
        Box(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
            BasicText(it, Modifier.baselineAt(baseline).material(), textStyle(size, 600), maxLines = 1)
        }
    }
}
