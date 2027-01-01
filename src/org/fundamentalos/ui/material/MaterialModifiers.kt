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

package org.fundamentalos.ui.material

import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt

/** How much darker the material gets on an always-on display with wallpaper. */
private const val DOZE_DIM = .15f

private val Opaque = { 1f }

/**
 * Fills whatever is drawn inside with the material; its alpha is kept. This is for text and
 * symbols; it needs a layer of its own. Shapes are cheaper with [surface] and [drawMaterial].
 *
 * @param tinted whether the user's own colour takes its place. It is chosen for the wallpaper, so not on a surface.
 * @param alpha only read while drawing. Better than a graphicsLayer around it, which would be a second layer and cut off
 * what reaches outside of the box.
 */
@Composable
fun Modifier.material(material: Material = Material.Primary, tinted: Boolean = true, alpha: () -> Float = Opaque): Modifier =
    this then MaterialElement(LocalBackdrop.current, material, tinted, alpha)

/** A surface of [material] in the given [shape]. It does not hold content: put that on top, symbols in
 * [Material.Primary] and text in [Material.ink]. [outset] is how far it reaches beyond this element on each side.
 * It is gone halfway to the always-on display, where only what is on it stays. */
@Composable
fun Modifier.surface(shape: Shape, material: Material = Material.Surface, outset: DpSize = DpSize.Zero): Modifier {
    val outline = remember(shape) { CachedOutline(shape) }
    val backdrop = LocalBackdrop.current
    return drawMaterial(material) {
        val alpha = 1 - 2 * backdrop.doze()
        if (alpha <= 0) return@drawMaterial
        val x = outset.width.toPx()
        val y = outset.height.toPx()
        translate(-x, -y) { drawOutline(outline.get(this, Size(size.width + 2 * x, size.height + 2 * y)), it, alpha) }
    }
}

/** Only the outline of the [shape], drawn inside of it. */
@Composable
fun Modifier.materialBorder(width: Dp, shape: Shape, material: Material = Material.Primary): Modifier =
    materialBorder({ width }, { DpSize.Zero }, shape, material)

/** The same for a border that is animated: both are only read while drawing. [outset] is how far it is outside, on each side. */
@Composable
fun Modifier.materialBorder(width: () -> Dp, outset: () -> DpSize, shape: Shape, material: Material = Material.Primary): Modifier {
    val outline = remember(shape) { CachedOutline(shape) }
    val border: DrawScope.(Brush) -> Unit = remember(outline, width, outset) {
        {
            val line = width().toPx()
            val x = outset().width.toPx() - line / 2
            val y = outset().height.toPx() - line / 2
            translate(-x, -y) { drawOutline(outline.get(this, Size(size.width + 2 * x, size.height + 2 * y)), it, style = Stroke(line)) }
        }
    }
    return drawMaterial(material, draw = border)
}

/** Draws with the material as a brush, without a layer: no more work than drawing the same shapes in one colour.
 * [tinted] is as in [Modifier.material]. */
@Composable
fun Modifier.drawMaterial(material: Material = Material.Primary, tinted: Boolean = true, draw: DrawScope.(Brush) -> Unit): Modifier =
    this then MaterialElement(LocalBackdrop.current, material, tinted, draw = draw)

private class CachedOutline(val shape: Shape) {
    private var size = Size.Unspecified
    private var density = 0f
    private var direction = LayoutDirection.Ltr
    private var outline: Outline? = null

    fun get(scope: DrawScope, s: Size = scope.size): Outline {
        outline?.let { if (s == size && scope.density == density && scope.layoutDirection == direction) return it }
        size = s
        density = scope.density
        direction = scope.layoutDirection
        return shape.createOutline(s, scope.layoutDirection, scope).also { outline = it }
    }
}

private data class MaterialElement(
    val state: BackdropState, val material: Material, val tinted: Boolean = true, val alpha: () -> Float = Opaque,
    val draw: (DrawScope.(Brush) -> Unit)? = null,
) : ModifierNodeElement<MaterialNode>() {
    override fun create() = MaterialNode(state, material, tinted, alpha, draw)
    override fun update(node: MaterialNode) {
        node.state = state
        node.material = material
        node.tinted = tinted
        node.alpha = alpha
        node.shapes = draw
    }
}

private class MaterialNode(
    var state: BackdropState, var material: Material, var tinted: Boolean, var alpha: () -> Float,
    var shapes: (DrawScope.(Brush) -> Unit)?,
) : Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {
    private var bounds by mutableStateOf(Rect.Zero)
    private val layer = Paint()
    private var shader: BitmapShader? = null
    private var shaderOf: ImageBitmap? = null

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val root = state.coordinates?.takeIf { it.isAttached } ?: return
        bounds = root.localBoundingBoxOf(coordinates, clipBounds = false)
    }

    /** The recoloured wallpaper as a brush, in this element's own coordinates. */
    private fun brush(image: ImageBitmap, root: Size, scale: Float): Brush {
        val s = shader?.takeIf { shaderOf === image }
            ?: BitmapShader(image.asAndroidBitmap(), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).also {
                it.filterMode = BitmapShader.FILTER_MODE_LINEAR
                shader = it
                shaderOf = image
            }
        s.setLocalMatrix(Matrix().apply {
            setScale(root.width * scale / image.width, root.height * scale / image.height)
            postTranslate(-bounds.left * scale, -bounds.top * scale)
        })
        return ShaderBrush(s)
    }

    private fun ContentDrawScope.drawShapes(draw: DrawScope.(Brush) -> Unit) {
        val b = state.backdrop
        val root = state.coordinates
        val tint = tint()
        if (tint != null) {
            draw(SolidColor(tint))
            dozeColor()?.let { draw(SolidColor(it)) }
        } else if (b == null || root == null || !root.isAttached || bounds.width <= 0f) draw(SolidColor(state.plain(material)))
        else {
            draw(brush(b.blurred(material), root.size.toSize(), size.width / bounds.width))
            dozeColor()?.let { draw(SolidColor(it)) }
        }
        drawContent()
    }

    private fun dozeColor(): Color? {
        val doze = state.doze()
        if (doze <= 0) return null
        if (state.dozeWallpaper) return Color.Black.copy(alpha = DOZE_DIM * doze)
        return if (tint() == null) material.doze.copy(alpha = doze) else null
    }

    /** What the user has chosen, already as dark as it gets for the always-on display. */
    private fun tint(): Color? {
        val alpha = when {
            !tinted -> return null
            material == Material.Primary || material == Material.Bright -> 1f
            material == Material.Secondary -> material.onPanel
            else -> return null
        }
        val lit = state.tint() ?: return null
        val doze = if (state.dozeWallpaper) 0f else state.doze()
        return (if (doze > 0) lerp(lit, (state.dozeTint ?: lit).dimmed(), doze) else lit).copy(alpha = alpha)
    }

    /** As much darker as [Material.Primary] gets without a wallpaper. */
    private fun Color.dimmed() = Color(red * .78f, green * .78f, blue * .78f)

    override fun ContentDrawScope.draw() {
        shapes?.let { return drawShapes(it) }
        layer.alpha = alpha()
        if (layer.alpha <= 0f) return
        val b = state.backdrop
        val root = state.coordinates
        // Glyphs may reach a little outside of their box.
        val pad = 12 * density
        if (b == null) {
            val plain = state.plain(material)
            drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, size).inflate(pad), layer) }
            drawContent()
            drawRect(plain, Offset(-pad, -pad), Size(size.width + 2 * pad, size.height + 2 * pad), blendMode = BlendMode.SrcIn)
            drawIntoCanvas { it.restore() }
            return
        }
        if (root == null || !root.isAttached || bounds.width <= 0f) {
            if (layer.alpha == 1f) drawContent()
            return
        }
        drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, size).inflate(pad), layer) }
        drawContent()
        val scale = size.width / bounds.width // of this element within the backdrop
        val dst = Size(root.size.width * scale, root.size.height * scale)
        val tint = tint()
        if (tint != null) drawRect(tint, Offset(-pad, -pad), Size(size.width + 2 * pad, size.height + 2 * pad), blendMode = BlendMode.SrcIn)
        else drawImage(
            b.blurred(material),
            dstOffset = IntOffset((-bounds.left * scale).roundToInt(), (-bounds.top * scale).roundToInt()),
            dstSize = IntSize(dst.width.roundToInt(), dst.height.roundToInt()),
            blendMode = BlendMode.SrcIn,
            filterQuality = FilterQuality.Low,
        )
        dozeColor()?.let {
            drawRect(it, Offset(-pad, -pad),
                Size(size.width + 2 * pad, size.height + 2 * pad), blendMode = BlendMode.SrcAtop)
        }
        drawIntoCanvas { it.restore() }
    }
}
