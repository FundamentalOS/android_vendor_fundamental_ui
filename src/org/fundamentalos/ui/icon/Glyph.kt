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

package org.fundamentalos.ui.icon

/** Our own line icons, drawn on a 24 x 24 grid. A path that starts with "!" is filled. */
enum class Glyph(vararg val paths: String) {
    Camera("M4 8.5a2 2 0 0 1 2-2h2l1.5-2h5l1.5 2h2a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2z",
        "M12 9.2a3.2 3.2 0 1 0 .01 0z"),
    Flashlight("M7.5 3.5h9v3.2l-2 3v10.8h-5V9.7l-2-3z", "M7.5 6.7h9", "M12 12.2v2.2"),
    Lock("!M7 10.5h10a1.2 1.2 0 0 1 1.2 1.2v7.1a1.2 1.2 0 0 1-1.2 1.2H7a1.2 1.2 0 0 1-1.2-1.2v-7.1A1.2 1.2 0 0 1 7 10.5z",
        "M8.5 10.5V7.7a3.5 3.5 0 0 1 7 0v2.8"),
    Image("M4 9V6a2 2 0 0 1 2-2h3", "M15 4h3a2 2 0 0 1 2 2v3", "M20 15v3a2 2 0 0 1-2 2h-3", "M9 20H6a2 2 0 0 1-2-2v-3",
        "M7 16l3.200-4 2.300 2.700 1.700-1.900L17 16z", "!M15.300 8.200a1.100 1.100 0 1 0 .01 0z"),
    More("!M6 10.600a1.400 1.400 0 1 0 .01 0z", "!M12 10.600a1.400 1.400 0 1 0 .01 0z", "!M18 10.600a1.400 1.400 0 1 0 .01 0z"),
    Bell("M6 17h12l-1.500-2.500V10.500a4.500 4.500 0 0 0-9 0v4z", "M10.300 19.500a1.900 1.900 0 0 0 3.400 0"),
    Plus("M12 5.500v13", "M5.500 12h13"),
    Minus("M6.500 12h11"),
    Close("M6.800 6.800l10.400 10.400", "M17.200 6.800L6.800 17.200"),
    Check("M5.500 12.800l4.300 4.300L18.500 7.500"),
    DoNotDisturb("M12 4a8 8 0 1 0 .01 0z", "M8.500 12h7"),
    /** [Bell] with a line across it. */
    BellOff("M8.200 8.200a4.500 4.500 0 0 0-.700 2.300v4L6 17h11", "M10.700 6.200a4.500 4.500 0 0 1 5.800 4.300v1.500",
        "M10.300 19.500a1.900 1.900 0 0 0 3.400 0", "M4.800 4.800l14.400 14.400"),
    Wallet("M6 6h12a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z", "M20 10h-4a2 2 0 0 0 0 4h4"),
    QrCode("M5.500 4.500H9a1 1 0 0 1 1 1V9a1 1 0 0 1-1 1H5.500a1 1 0 0 1-1-1V5.500a1 1 0 0 1 1-1z",
        "M15 4.500h3.500a1 1 0 0 1 1 1V9a1 1 0 0 1-1 1H15a1 1 0 0 1-1-1V5.500a1 1 0 0 1 1-1z",
        "M5.500 14H9a1 1 0 0 1 1 1v3.500a1 1 0 0 1-1 1H5.500a1 1 0 0 1-1-1V15a1 1 0 0 1 1-1z",
        "M14 14h1.500", "M19.500 14v2", "M14 17.500v2h2", "M19.500 19.500h.01"),
    VideoCamera("M5.500 7H13a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2H5.500a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2z",
        "M15 10.800l4.500-2.600a.670 .670 0 0 1 1 .580v6.440a.670 .670 0 0 1-1 .580L15 13.200"),
    Home("M5 10.900a2 2 0 0 1 .750-1.560l5-4a2 2 0 0 1 2.500 0l5 4a2 2 0 0 1 .750 1.560V17a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2z",
        "M9.500 19v-3.500a2.500 2.500 0 0 1 5 0V19"),
    Note("M11.500 5.500H7a2 2 0 0 0-2 2V17a2 2 0 0 0 2 2h9.500a2 2 0 0 0 2-2v-4.500",
        "M10 14l.500-2.600 7-7a1.480 1.480 0 0 1 2.100 2.100l-7 7z"),
    Calculator("M7.500 4h9a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-9a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M9.200 8.300h5.600",
        "!M9.200 11.300a1.200 1.200 0 1 0 .01 0z", "!M14.800 11.300a1.200 1.200 0 1 0 .01 0z",
        "!M9.200 14.900a1.200 1.200 0 1 0 .01 0z", "!M14.800 14.900a1.200 1.200 0 1 0 .01 0z"),
    Calendar("M6.500 5.500h11a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2h-11a2 2 0 0 1-2-2v-10a2 2 0 0 1 2-2z", "M4.500 10.300h15",
        "M8.500 3.500v2", "M15.500 3.500v2", "!M15.500 13.700a1.200 1.200 0 1 0 .01 0z"),
    Music("M9.500 17V6.500l9-2V15", "M7.250 14.750a2.250 2.250 0 1 0 .01 0z", "M16.250 12.750a2.250 2.250 0 1 0 .01 0z"),
}
