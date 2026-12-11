// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Album: ColorOS `app_ic_tab_album` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Album: ImageVector
    get() = _album

private val _album: ImageVector by lazy {
    outlineVector(
        name = "Album",
        paths = listOf(
            roundedRectPath(3.8f, 7.2f, 16.4f, 13.0f, 3.0f),
            "M6.4,4.2H17.6",
        ),
    )
}
