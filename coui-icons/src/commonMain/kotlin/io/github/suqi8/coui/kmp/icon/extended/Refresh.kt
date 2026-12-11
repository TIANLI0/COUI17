// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Refresh: ColorOS `icon_aigc_refresh` (com.coloros.note_16.7.2). */
val COUIIcons.Refresh: ImageVector
    get() = _refresh

private val _refresh: ImageVector by lazy {
    outlineVector(
        name = "Refresh",
        paths = listOf("M19.8,12 A7.8,7.8 0 1,1 17.5,6.48 L19.6,8.4 M19.6,4.2 V8.4 H15.4"),
        autoMirror = true,
    )
}
