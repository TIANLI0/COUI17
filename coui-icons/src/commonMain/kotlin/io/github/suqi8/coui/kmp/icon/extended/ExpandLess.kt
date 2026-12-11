// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** ExpandLess: ColorOS `coui_line_arrow_expanded` (com.coloros.calendar_17.6.20). */
val COUIIcons.ExpandLess: ImageVector
    get() = _expandLess

private val _expandLess: ImageVector by lazy {
    outlineVector(
        name = "ExpandLess",
        paths = listOf(
            "M6.5,14.5L12.0,9.0L17.5,14.5",
        ),
    )
}
