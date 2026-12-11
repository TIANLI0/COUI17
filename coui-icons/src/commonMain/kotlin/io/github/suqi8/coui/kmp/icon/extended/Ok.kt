// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Ok: ColorOS `coui_menu_ic_save_normal` (settings_17.0.0). */
val COUIIcons.Ok: ImageVector
    get() = _ok

private val _ok: ImageVector by lazy {
    outlineVector(
        name = "Ok",
        paths = listOf("M4.8,12.4 L9.6,17.2 L19.2,7.2"),
    )
}
