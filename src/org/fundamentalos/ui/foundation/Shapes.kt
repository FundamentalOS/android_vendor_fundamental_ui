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

package org.fundamentalos.ui.foundation

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import com.kyant.shapes.RectangleCornerRadii
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.UnevenRoundedRectangle

/**
 * Round corners whose curvature grows and falls gradually, like those of the Weather app. Use this
 * instead of RoundedCornerShape everywhere. Circles stay CircleShape.
 */
fun continuous(radius: Dp): Shape = RoundedRectangle(radius)

/** The same with a radius for each corner. */
fun continuous(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): Shape =
    UnevenRoundedRectangle(RectangleCornerRadii(topStart, topEnd, bottomEnd, bottomStart))

/** Round ends, for buttons that are wider than high. */
val PillShape: Shape = Capsule()

fun DrawScope.drawContinuous(brush: Brush, topLeft: Offset, size: Size, radius: Float, style: DrawStyle = Fill) {
    // Moves the path and not the canvas, which would move the brush as well.
    drawPath(continuousPath(size, radius).apply { translate(topLeft) }, brush, style = style)
}

/** A rectangle with [continuous] corners, all in pixels. */
fun continuousPath(size: Size, radius: Float): Path =
    Path().apply { addOutline(continuous(radius.dp).createOutline(size, LayoutDirection.Ltr, Density(1f))) }

/**
 * What to clip with under a line drawn along [continuous] corners of [radius]: ordinary round corners, which the GPU
 * clips without a mask, along the middle of the line. The two differ by at most 1.6 % of the radius, so the line
 * covers it as long as [inset], half of its width, is more than that.
 */
fun underLine(inset: Float, radius: Float): Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Rounded(RoundRect(Rect(Offset.Zero, size).deflate(inset), CornerRadius((radius - inset).coerceAtLeast(0f))))
}

/**
 * What fits into this shape with the same distance [by] to it everywhere. For [continuous] corners a smaller radius
 * would not do: only arcs of circles stay parallel that way.
 */
fun Shape.inset(by: Dp): Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val d = with(density) { by.toPx() }
        val outer = Path().apply { addOutline(this@inset.createOutline(Size(size.width + 2 * d, size.height + 2 * d), layoutDirection, density)) }
        val band = android.graphics.Path()
        android.graphics.Paint().apply {
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 2 * d
            strokeJoin = android.graphics.Paint.Join.ROUND
        }.getFillPath(outer.asAndroidPath(), band)
        return Outline.Generic(Path.combine(PathOperation.Difference, outer, band.asComposePath()).apply { translate(Offset(-d, -d)) })
    }
}

/** Only the bottom right corner of such an outline, which ends at 0, 0. It takes a while, so it should be kept. */
fun continuousCorner(radius: Float): Path {
    val side = 6 * radius
    val measure = PathMeasure().apply { setPath(continuousPath(Size(side, side), radius), true) }
    val steps = 400
    val inside = (0..steps).map { it * measure.length / steps }
        .filter { d -> measure.getPosition(d).let { it.x > side - radius && it.y > side - radius } }
    return Path().apply {
        measure.getSegment(inside.first(), inside.last(), this, true)
        translate(-Offset(side, side))
    }
}
