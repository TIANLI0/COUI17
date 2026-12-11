// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Undo: ColorOS `color_menu_ic_undo_normal` (com.coloros.note_16.7.2). */
val COUIIcons.Undo: ImageVector
    get() = _undo

private val _undo: ImageVector by lazy {
    outlineVector(
        name = "Undo",
        paths = listOf(
            "M20.0,17.0A8.0,8.0 0 0,0 4.6,12.9",
            "M4.2,8.1L4.5,13.1L9.5,12.8",
        ),
        autoMirror = true,
    )
}
