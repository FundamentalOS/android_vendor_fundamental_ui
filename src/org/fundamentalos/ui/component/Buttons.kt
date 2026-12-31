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

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.fundamentalos.ui.foundation.PillShape
import org.fundamentalos.ui.foundation.textStyle
import org.fundamentalos.ui.icon.Glyph
import org.fundamentalos.ui.icon.GlyphIcon
import org.fundamentalos.ui.interaction.pressable
import org.fundamentalos.ui.material.Material
import org.fundamentalos.ui.material.material
import org.fundamentalos.ui.material.surface

/** A round surface with a symbol on it: ours, or else that of an app. It does nothing by itself. */
@Composable
fun RoundFace(
    glyph: Glyph?, modifier: Modifier = Modifier, icon: Drawable? = null, symbol: Dp = 24.dp, stroke: Float = 2f,
    surface: Material = Material.Surface,
) =
    Box(modifier, Alignment.Center) {
        Box(Modifier.fillMaxSize().surface(CircleShape, surface))
        if (glyph != null) GlyphIcon(glyph, Modifier.size(symbol).material(tinted = false), stroke = stroke)
        else if (icon != null) Canvas(Modifier.size(symbol).material(tinted = false)) {
            icon.setTint(android.graphics.Color.WHITE)
            icon.setBounds(0, 0, size.width.toInt(), size.height.toInt())
            drawIntoCanvas { icon.draw(it.nativeCanvas) }
        }
    }

@Composable
fun RoundButton(glyph: Glyph, label: String, modifier: Modifier = Modifier, size: Dp = 40.dp, onClick: () -> Unit) =
    RoundFace(glyph, modifier.size(size).pressable(1.15f, label = label, onClick = onClick), symbol = size * .55f, stroke = 1.9f)

@Composable
fun PillButton(text: String, modifier: Modifier = Modifier, glyph: Glyph? = null, height: Dp = 46.dp, onClick: () -> Unit) =
    Box(modifier.height(height).pressable(1.08f, label = text, onClick = onClick), Alignment.Center) {
        Box(Modifier.matchParentSize().surface(PillShape, Material.SurfaceDim))
        Row(Modifier.padding(horizontal = 22.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            if (glyph != null) GlyphIcon(glyph, Modifier.size(21.dp), Material.SurfaceDim.ink)
            BasicText(text, style = textStyle(16f, 600, Material.SurfaceDim.ink))
        }
    }

/** A small minus; it reacts to touches a little outside of it as well. */
@Composable
fun RemoveBadge(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    Box(modifier.size(36.dp).pressable(label = label, onClick = onClick), Alignment.Center) {
        RoundFace(Glyph.Minus, Modifier.size(22.dp), symbol = 18.dp, stroke = 2.6f)
    }
