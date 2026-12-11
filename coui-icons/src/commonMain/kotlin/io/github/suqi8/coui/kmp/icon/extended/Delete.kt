// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Delete: ColorOS `tool_menu_ic_delete_normal` (settings_17.0.0). */
val COUIIcons.Delete: ImageVector
    get() = _delete

private val _delete: ImageVector by lazy {
    outlineVector(
        name = "Delete",
        paths = listOf("M4.5,6.8 H19.5 M9.2,6.8 V4.8 C9.2,4.1 9.7,3.6 10.4,3.6 H13.6 C14.3,3.6 14.8,4.1 14.8,4.8 V6.8 M6.4,6.8 L7.2,18.2 C7.3,19.5 8.2,20.4 9.5,20.4 H14.5 C15.8,20.4 16.7,19.5 16.8,18.2 L17.6,6.8 M10.2,10.6 V16.4 M13.8,10.6 V16.4"),
        autoMirror = true,
    )
}
