// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Playlist: ColorOS 17 unified 24dp playlist icon. */
val COUIIcons.Playlist: ImageVector
    get() = _playlist

private val _playlist: ImageVector by lazy {
    outlineVector(
        name = "Playlist",
        paths = listOf(
            "M4.2,5.6C4.2,4.95 4.95,4.55 5.5,4.9L8.9,7.0C9.45,7.35 9.45,8.05 8.9,8.4L5.5,10.5C4.95,10.85 4.2,10.45 4.2,9.8Z",
            "M12.2,7.6H19.8",
            "M4.2,13.2H19.8",
            "M4.2,18.4H19.8",
        ),
    )
}
