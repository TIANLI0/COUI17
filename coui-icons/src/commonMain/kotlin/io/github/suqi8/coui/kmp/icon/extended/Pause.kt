// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Pause: ColorOS `photoeditorpage_menu_pause` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Pause: ImageVector
    get() = _pause

private val _pause: ImageVector by lazy {
    outlineVector(
        name = "Pause",
        paths = listOf(
            roundedRectPath(6.6f, 5.2f, 3.2f, 13.6f, 1.6f),
            roundedRectPath(14.2f, 5.2f, 3.2f, 13.6f, 1.6f),
        ),
    )
}
