// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Sort: ColorOS `clear_filter_icon` (com.coloros.phonemanager_17.5.3). */
val COUIIcons.Sort: ImageVector
    get() = _sort

private val _sort: ImageVector by lazy {
    outlineVector(
        name = "Sort",
        paths = listOf("M4.2,6.5 H19.8 M4.2,12 H15.2 M4.2,17.5 H10.6"),
    )
}
