// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Copy: ColorOS `note_ic_copy_normal` (com.coloros.note_16.7.2). */
val COUIIcons.Copy: ImageVector
    get() = _copy

private val _copy: ImageVector by lazy {
    outlineVector(
        name = "Copy",
        paths = listOf("M10.6,7.8 H17.6 A2.6,2.6 0 0,1 20.2,10.4 V17.8 A2.6,2.6 0 0,1 17.6,20.4 H10.6 A2.6,2.6 0 0,1 8.0,17.8 V10.4 A2.6,2.6 0 0,1 10.6,7.8 Z M15.8,7.8 V5.8 C15.8,4.6 14.8,3.6 13.6,3.6 H6.0 C4.8,3.6 3.8,4.6 3.8,5.8 V14.0 C3.8,15.2 4.8,16.2 6.0,16.2 H8.0"),
    )
}
