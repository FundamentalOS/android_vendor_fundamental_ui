/*
 * Copyright (C) 2026-2027 FundamentalOS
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

package org.fundamentalos.ui.interaction

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Long enough not to happen in a pocket, short enough not to be a wait. */
const val HOLD_MILLIS = 280

/**
 * Grows under the finger with a vibration and springs back when let go, also after a very short tap.
 * With [hold] it grows while it is held for that long and only then acts; accessibility services
 * act at once.
 */
@Composable
fun Modifier.pressable(scale: Float = 1.25f, hold: Int = 0, label: String? = null, onClick: () -> Unit): Modifier {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val size = remember { Animatable(1f) }
    val click by rememberUpdatedState(onClick)
    return semantics {
        role = Role.Button
        if (label != null) contentDescription = label
        onClick { click(); true }
    }.graphicsLayer { scaleX = size.value; scaleY = size.value }.pointerInput(hold) {
        var back: Job? = null
        detectTapGestures(
            onPress = {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                back?.cancel() // or it would let go of this press as well
                val grow = scope.launch { size.animateTo(scale, tween(maxOf(110, hold), easing = FastOutSlowInEasing)) }
                if (hold == 0) {
                    if (tryAwaitRelease()) {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY_RELEASE)
                        click()
                    }
                } else if (withTimeoutOrNull(hold.toLong()) { tryAwaitRelease() } == null) {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    click()
                    tryAwaitRelease()
                }
                back = scope.launch {
                    if (hold == 0) grow.join() else grow.cancelAndJoin()
                    size.animateTo(1f, spring(.45f, 420f))
                }
            },
        )
    }
}

/** A tap only: on a large area a swipe would otherwise often end inside of it and count as one. */
fun Modifier.tap(onTap: () -> Unit) = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown()
        val up = waitForUpOrCancellation()
        if (up != null && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) {
            up.consume()
            onTap()
        }
    }
}
