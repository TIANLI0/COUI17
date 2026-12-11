// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Hide: ColorOS `coui_btn_eye_off` (settings_17.0.0). */
val COUIIcons.Hide: ImageVector
    get() = _hide

private val _hide: ImageVector by lazy {
    outlineVector(
        name = "Hide",
        paths = listOf("M3.6,3.6 L20.4,20.4 M10.1,6.0 C10.7,5.85 11.35,5.8 12,5.8 C15.8,5.8 19.2,7.8 21.2,12 C20.35,13.75 19.2,15.15 17.85,16.15 M6.15,7.85 C4.8,8.85 3.65,10.25 2.8,12 C4.8,16.2 8.2,18.2 12,18.2 C13.25,18.2 14.45,17.95 15.55,17.5 M9.8,10.1 A2.8,2.8 0 0,0 13.9,14.2"),
    )
}
