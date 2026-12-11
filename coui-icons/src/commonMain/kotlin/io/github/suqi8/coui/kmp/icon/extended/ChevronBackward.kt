// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** ChevronBackward: ColorOS `coui_ic_chevron_start` (com.coloros.calendar_17.6.20). */
val COUIIcons.ChevronBackward: ImageVector
    get() = _chevronBackward

private val _chevronBackward: ImageVector by lazy {
    outlineVector(
        name = "ChevronBackward",
        paths = listOf("M14.5,6.2 L8.7,12 L14.5,17.8"),
        autoMirror = true,
    )
}
