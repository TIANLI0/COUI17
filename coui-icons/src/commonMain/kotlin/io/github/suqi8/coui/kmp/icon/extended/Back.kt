// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Back: ColorOS `coui_back_arrow_normal` (settings_17.0.0). */
val COUIIcons.Back: ImageVector
    get() = _back

private val _back: ImageVector by lazy {
    outlineVector(
        name = "Back",
        paths = listOf(
            "M10.4,5.2L3.6,12.0L10.4,18.8",
            "M3.6,12.0H20.4",
        ),
        autoMirror = true,
    )
}
