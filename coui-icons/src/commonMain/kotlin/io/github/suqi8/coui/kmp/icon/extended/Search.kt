// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Search: ColorOS `ic_menu_search_normal` (settings_17.0.0). */
val COUIIcons.Search: ImageVector
    get() = _search

private val _search: ImageVector by lazy {
    outlineVector(
        name = "Search",
        paths = listOf("M4.1,10.8 A6.7,6.7 0 1,0 17.5,10.8 A6.7,6.7 0 1,0 4.1,10.8 Z M15.6,15.6 L20.0,20.0"),
    )
}
