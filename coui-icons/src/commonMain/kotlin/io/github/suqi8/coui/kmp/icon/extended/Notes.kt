// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Notes: ColorOS `drawable/color_menu_ic_note_normal` (com.coloros.note_16.7.2). */
val COUIIcons.Notes: ImageVector
    get() = _notes

private val _notes: ImageVector by lazy {
    outlineVector(
        name = "Notes",
        paths = listOf("M14.2,4.2 H6.6 C4.85,4.2 3.8,5.25 3.8,7.0 V17.4 C3.8,19.15 4.85,20.2 6.6,20.2 H17.0 C18.75,20.2 19.8,19.15 19.8,17.4 V10.6 M7.4,9.4 H11.8 M7.4,13.4 H14.2 M19.6,4.0 L20.4,4.8 C20.8,5.2 20.8,5.8 20.4,6.2 L14.6,12.0 L11.8,12.6 L12.4,9.8 L18.2,4.0 C18.6,3.6 19.2,3.6 19.6,4.0 Z"),
    )
}
