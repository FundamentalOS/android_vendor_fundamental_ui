<!--
     Copyright (C) 2026 FundamentalOS
     SPDX-License-Identifier: Apache-2.0
-->
# FundamentalUi

The parts the user interface of FundamentalOS is made of, for Compose. Link `FundamentalUi` statically.

| Package | What is in it |
| --- | --- |
| `foundation` | Type, placing text by its baseline, continuous corners, the curve for motion. No user interface of its own. |
| `material` | The translucent material: its recipes (`Material`), where it takes its colours from (`Backdrop`), and the modifiers that draw with it. |
| `icon` | The glyphs, and drawing them. |
| `interaction` | What happens under the finger: press, hold, tap. |
| `component` | Buttons, panels, gauges, sliders, lines of text that change. |

`component` may use all the others, `foundation` none of them, and the three in between only `foundation`. What only one
app needs stays in that app until a second one needs it.

`res/font/inter.ttf` is [Inter](https://github.com/rsms/inter), see `Inter-OFL.txt`.
