// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Add: ColorOS `menu_ic_add_normal` (settings_17.0.0). */
val COUIIcons.Add: ImageVector
    get() = _add

private val _add: ImageVector by lazy {
    outlineVector(
        name = "Add",
        paths = listOf("M12,4.8 V19.2 M4.8,12 H19.2"),
    )
}
