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

package org.fundamentalos.ui.material

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * A wallpaper that does not move, with its blurred, recoloured copies. They are computed once, at an eighth of the
 * size, so that drawing the material costs no more than drawing a picture.
 */
class StillBackdrop private constructor(
    val wallpaper: ImageBitmap,
    override val dim: Float,
    override val soft: ImageBitmap,
    override val dozeScrim: Float,
    override val behind: Float,
    private val blurred: Map<Material, ImageBitmap>,
) : Backdrop {
    override fun blurred(m: Material): ImageBitmap = blurred.getValue(m)

    companion object {
        private const val SHRINK = 8
        /** The blur of [soft]. */
        private const val SOFT = 10f

        /** [source] is cropped to [width] x [height]; [density] is that of the display. Slow: not for the main thread. */
        fun create(source: Bitmap, width: Int, height: Int, density: Float): StillBackdrop {
            val full = crop(source, width, height)
            val w = ceil(width / SHRINK.toFloat()).toInt()
            val h = ceil(height / SHRINK.toFloat()).toInt()
            val pixels = IntArray(w * h)
            shrink(full, w, h).getPixels(pixels, 0, w, 0, 0, w, h)
            val c = Array(3) { i -> FloatArray(w * h) { (pixels[it] shr (16 - 8 * i) and 255) / 255f } }

            var sum = 0.0
            val area = (h * Backdrop.BEHIND_TOP).toInt() * w until (h * Backdrop.BEHIND_BOTTOM).toInt() * w
            for (i in area) sum += .2126 * Backdrop.linear(c[0][i]) + .7152 * Backdrop.linear(c[1][i]) + .0722 * Backdrop.linear(c[2][i])
            val dim = Backdrop.dimFor(sum / area.count())

            for (y in 0 until h) {
                val k = 1 - dim * (1 - y / (h * Backdrop.DIM_END)).coerceAtLeast(0f)
                for (x in 0 until w) for (p in c) p[y * w + x] *= k
            }
            val behind = area.sumOf { .2126 * Backdrop.linear(c[0][it]) + .7152 * Backdrop.linear(c[1][it]) + .0722 * Backdrop.linear(c[2][it]) } / area.count()
            val blurs = Material.presets.map { it.sigma }.distinct().associateWith { sigma ->
                Array(3) { c[it].copyOf().also { p -> blur(p, w, h, sigma * density / SHRINK) } }
            }
            val soft = blurs.getValue(SOFT)
            var luma = 0.0
            for (i in 0 until w * h) luma += .2126 * soft[0][i] + .7152 * soft[1][i] + .0722 * soft[2][i]
            val scrim = Backdrop.dozeScrimFor(luma / (w * h))
            return StillBackdrop(full.asImageBitmap(), dim, recolour(soft, w, h, Material(1f, 1f, 0f)), scrim, behind.toFloat(),
                Material.presets.associateWith { recolour(blurs.getValue(it.sigma), w, h, it) })
        }

        private fun crop(b: Bitmap, w: Int, h: Int): Bitmap {
            val s = maxOf(w / b.width.toFloat(), h / b.height.toFloat())
            val sw = (w / s).roundToInt().coerceIn(1, b.width)
            val sh = (h / s).roundToInt().coerceIn(1, b.height)
            val part = Bitmap.createBitmap(b, (b.width - sw) / 2, (b.height - sh) / 2, sw, sh)
            return Bitmap.createScaledBitmap(part, w, h, true)
        }

        /** Halves repeatedly, so that every pixel counts. */
        private fun shrink(b: Bitmap, w: Int, h: Int): Bitmap {
            var r = b
            while (r.width >= w * 2) r = Bitmap.createScaledBitmap(r, r.width / 2, r.height / 2, true)
            return Bitmap.createScaledBitmap(r, w, h, true)
        }

        private fun blur(p: FloatArray, w: Int, h: Int, sigma: Float) {
            val n = ceil(sigma * 3).toInt()
            val k = FloatArray(2 * n + 1) { exp(-(it - n) * (it - n) / (2 * sigma * sigma)) }
            val t = FloatArray(p.size)
            fun pass(from: FloatArray, to: FloatArray, dx: Int, dy: Int) {
                for (y in 0 until h) for (x in 0 until w) {
                    var sum = 0f
                    var total = 0f
                    for (i in -n..n) {
                        val qx = x + dx * i
                        val qy = y + dy * i
                        if (qx < 0 || qy < 0 || qx >= w || qy >= h) continue
                        sum += from[qy * w + qx] * k[i + n]
                        total += k[i + n]
                    }
                    to[y * w + x] = sum / total
                }
            }
            pass(p, t, 1, 0)
            pass(t, p, 0, 1)
        }

        private fun recolour(c: Array<FloatArray>, w: Int, h: Int, v: Material): ImageBitmap {
            val out = IntArray(w * h) { i ->
                var r = c[0][i]
                var g = c[1][i]
                var b = c[2][i]
                var l = .2126f * r + .7152f * g + .0722f * b
                if (v.cap < 1 && l > 0) {
                    val m = v.cap * (1 - exp(-l / v.cap))
                    r *= m / l; g *= m / l; b *= m / l
                    l = m
                }
                // On dark wallpapers the iPhone adds a little more (measured at a luma of 0.32 to 0.37).
                val add = v.add + v.lift * (1 - ((l - .38f) / .12f).coerceIn(0f, 1f))
                fun f(x: Float): Int {
                    val y = (v.contrast * (l + v.saturation * (x - l)) + add).coerceIn(0f, 1f)
                    return ((y + v.white * (1 - y)) * 255).roundToInt()
                }
                (255 shl 24) or (f(r) shl 16) or (f(g) shl 8) or f(b)
            }
            return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
    }
}
