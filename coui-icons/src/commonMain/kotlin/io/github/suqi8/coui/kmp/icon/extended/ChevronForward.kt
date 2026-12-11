// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** ChevronForward: ColorOS `coui_ic_chevron_end` (com.coloros.calendar_17.6.20). */
val COUIIcons.ChevronForward: ImageVector
    get() = _chevronForward

private val _chevronForward: ImageVector by lazy {
    outlineVector(
        name = "ChevronForward",
        paths = listOf("M9.5,6.2 L15.3,12 L9.5,17.8"),
        autoMirror = true,
    )
}
