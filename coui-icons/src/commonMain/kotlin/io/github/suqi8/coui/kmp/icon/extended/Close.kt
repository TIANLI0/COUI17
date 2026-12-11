// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Close: ColorOS `coui_menu_ic_cancel_normal` (settings_17.0.0). */
val COUIIcons.Close: ImageVector
    get() = _close

private val _close: ImageVector by lazy {
    outlineVector(
        name = "Close",
        paths = listOf("M6.2,6.2 L17.8,17.8 M17.8,6.2 L6.2,17.8"),
    )
}
