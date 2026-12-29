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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Changes what it shows by moving up: the old goes out at the top while the new comes in from below. Where there
 * was nothing before, or is nothing afterwards, it only fades.
 */
@Composable
fun <T : Any> Rolling(shown: T?, modifier: Modifier = Modifier, alignment: Alignment = Alignment.Center, content: @Composable (T) -> Unit) {
    val step = with(LocalDensity.current) { 14.dp.roundToPx() }
    AnimatedContent(shown, modifier, {
        val move = spring<IntOffset>(.8f, 500f)
        val moves = initialState != null && targetState != null
        val enter = fadeIn(tween(220)).let { if (moves) slideInVertically(move) { step } + it else it }
        val exit = fadeOut(tween(140)).let { if (moves) slideOutVertically(move) { -step } + it else it }
        (enter togetherWith exit).using(SizeTransform(clip = false))
    }, alignment) { if (it != null) content(it) }
}

/** By then [Rolling] has come to rest. */
const val ROLLING_MILLIS = 600L
