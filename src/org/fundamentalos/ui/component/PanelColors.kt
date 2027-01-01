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

package org.fundamentalos.ui.component

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import org.fundamentalos.ui.material.Material

/** What to draw with on a panel. */
@Immutable
class PanelColors private constructor(val dark: Boolean, val material: Material) {
    /** Text and symbols. */
    val ink = material.ink
    val secondary = ink.copy(alpha = Material.Secondary.onPanel)
    /** Behind a group or a choice on the panel; Apple's "tertiary fill" on the same material. */
    val tile = ink.copy(alpha = Material.Surface.onPanel)
    /** Behind a control that lies on the blurred screen itself. There, dark ones look dull in the light theme. */
    val control = if (dark) tile else Color.White.copy(alpha = .45f)

    companion object {
        val Dark = PanelColors(true, Material.PanelDark)
        val Light = PanelColors(false, Material.PanelLight)
    }
}

/** The colours of the panel around, for its content. */
val LocalPanelColors = staticCompositionLocalOf { PanelColors.Dark }
