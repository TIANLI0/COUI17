// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** SelectAll: ColorOS `color_menu_ic_all_sel_normal` (com.coloros.note_16.7.2). */
val COUIIcons.SelectAll: ImageVector
    get() = _selectAll

private val _selectAll: ImageVector by lazy {
    outlineVector(
        name = "SelectAll",
        paths = listOf(
            roundedRectPath(8.0f, 7.8f, 12.2f, 12.6f, 2.6f),
            "M15.8,7.8V5.8C15.8,4.6 14.8,3.6 13.6,3.6H6.0C4.8,3.6 3.8,4.6 3.8,5.8V14.0C3.8,15.2 4.8,16.2 6.0,16.2H8.0",
            "M11.2,14.2L13.2,16.2L17.0,12.2",
        ),
    )
}
