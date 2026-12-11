// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** RemoveContact: ColorOS `ic_person_remove` (settings_17.0.0). */
val COUIIcons.RemoveContact: ImageVector
    get() = _removeContact

private val _removeContact: ImageVector by lazy {
    outlineVector(
        name = "RemoveContact",
        paths = listOf("M6.3,7.8 A3.2,3.2 0 1,0 12.7,7.8 A3.2,3.2 0 1,0 6.3,7.8 Z M3.6,19.2 C3.6,15.9 6.1,13.8 9.5,13.8 C12.9,13.8 15.4,15.9 15.4,19.2 M15.8,11.5 H20.8"),
    )
}
