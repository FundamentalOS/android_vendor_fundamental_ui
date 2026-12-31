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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import org.fundamentalos.ui.foundation.Standard
import org.fundamentalos.ui.foundation.continuous
import org.fundamentalos.ui.foundation.inset
import org.fundamentalos.ui.foundation.textStyle
import org.fundamentalos.ui.material.BackdropState
import org.fundamentalos.ui.material.LocalBackdrop
import org.fundamentalos.ui.material.Material
import org.fundamentalos.ui.material.surface

/**
 * A panel of blurred wallpaper that slides up from the bottom. Drag it down by its top or, if it is
 * modal, tap outside to close it. Follows the system's theme unless told otherwise.
 *
 * When [shown] changes to something else, the panel stays, takes on the new size and only its
 * content is exchanged.
 *
 * It needs [LocalBackdrop]. Inside of it, everything made of a [Material] is
 * [PanelColors.ink] of some opacity, so what looks right on the wallpaper can be shown on a panel as well.
 */
@Composable
fun <T : Any> BoxScope.Panel(
    /** What the panel is about; null closes it. */
    shown: T?,
    title: (T) -> String,
    onClose: () -> Unit,
    /** Space left free below; it always stays above the navigation bar. */
    bottom: (T) -> Dp = { MARGIN },
    dark: Boolean = isSystemInDarkTheme(),
    /** Whether a tap outside only closes the panel. If not, what is behind stays usable and closes it itself. */
    modal: Boolean = true,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    val colors = if (dark) PanelColors.Dark else PanelColors.Light
    val close by rememberUpdatedState(onClose)
    var last by remember { mutableStateOf(shown) }
    if (shown != null) last = shown
    if (shown != null && modal) Box(Modifier.fillMaxSize().clickable(null, null, onClick = onClose))
    AnimatedVisibility(shown != null, Modifier.align(Alignment.BottomCenter), slideInVertically { it } + fadeIn(), slideOutVertically { it } + fadeOut()) {
        val now = last ?: return@AnimatedVisibility // on its way out it still shows the last one
        val navigation = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val below by animateDpAsState(maxOf(bottom(now), navigation), tween(CHANGE, easing = Standard))
        val scope = rememberCoroutineScope()
        val drag = remember { Animatable(0f) }
        LaunchedEffect(shown) { if (shown != null) drag.animateTo(0f) }
        Box(Modifier.offset { IntOffset(0, drag.value.roundToInt()) }.padding(start = MARGIN, end = MARGIN, bottom = below).fillMaxWidth()
            .semantics { paneTitle = title(now); dismiss { close(); true } }.clip(RoundedCornerShape(CORNER)).pointerInput(Unit) {}) {
            Box(Modifier.matchParentSize().surface(continuous(CORNER), colors.material))
            CompositionLocalProvider(
                LocalPanelColors provides colors,
                LocalBackdrop provides remember(colors) { BackdropState(null, colors.ink) },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(Modifier.fillMaxWidth().pointerInput(Unit) {
                        val back = { scope.launch { drag.animateTo(0f, spring(stiffness = 500f)) } }
                        detectVerticalDragGestures(
                            onDragEnd = { if (drag.value > 60.dp.toPx()) close() else back() }, onDragCancel = { back() },
                        ) { change, dy ->
                            change.consume()
                            scope.launch { drag.snapTo((drag.value + dy).coerceAtLeast(0f)) }
                        }
                    }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.padding(top = 8.dp).size(38.dp, 5.dp).background(colors.ink.copy(alpha = .35f), CircleShape))
                        Exchange(now) {
                            BasicText(title(it), Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 16.dp).semantics { heading() },
                                textStyle(17f, 600, colors.ink).copy(textAlign = TextAlign.Center))
                        }
                    }
                    Exchange(now) { Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { content(it) } }
                }
            }
        }
    }
}

private val MARGIN = 10.dp
/** From the edge of a panel to what is on it. */
val PANEL_PADDING = 18.dp

private val CORNER = 36.dp
private val TILE = continuous(CORNER).inset(PANEL_PADDING)
private const val CHANGE = 350

@Composable
fun <T> Exchange(now: T, key: (T) -> Any? = { it }, clip: Boolean = false, content: @Composable (T) -> Unit) = AnimatedContent(now, transitionSpec = {
    (fadeIn(tween(200, 80)) togetherWith fadeOut(tween(100))).using(SizeTransform(clip) { _, _ -> tween(CHANGE, easing = Standard) })
}, contentKey = key) { content(it) }

/** The background of a choice on a panel. Its corners have the same centre as those of the panel. */
@Composable
fun Modifier.panelTile(selected: Boolean = false): Modifier {
    val colors = LocalPanelColors.current
    return background(colors.tile, TILE).then(if (selected) Modifier.border(2.dp, colors.ink, TILE) else Modifier)
}
