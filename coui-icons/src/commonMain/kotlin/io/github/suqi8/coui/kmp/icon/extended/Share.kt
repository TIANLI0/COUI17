// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Share: ColorOS `menu_ic_about_share_normal` (settings_17.0.0). */
val COUIIcons.Share: ImageVector
    get() = _share

private val _share: ImageVector by lazy {
    outlineVector(
        name = "Share",
        paths = listOf(
            circlePath(6.2f, 12.0f, 2.6f),
            circlePath(17.4f, 6.2f, 2.6f),
            circlePath(17.4f, 17.8f, 2.6f),
            "M8.51,10.80L15.09,7.40",
            "M8.51,13.20L15.09,16.60",
        ),
    )
}
