// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** ExpandMore: ColorOS `coui_line_arrow_collapsed` (com.coloros.calendar_17.6.20). */
val COUIIcons.ExpandMore: ImageVector
    get() = _expandMore

private val _expandMore: ImageVector by lazy {
    outlineVector(
        name = "ExpandMore",
        paths = listOf(
            "M6.5,9.5L12.0,15.0L17.5,9.5",
        ),
    )
}
