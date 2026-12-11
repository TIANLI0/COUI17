// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Music: ColorOS `videoeditor_ic_menu_music` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Music: ImageVector
    get() = _music

private val _music: ImageVector by lazy {
    outlineVector(
        name = "Music",
        paths = listOf(
            circlePath(9.0f, 16.8f, 3.2f),
            "M12.2,16.8V5.6C12.2,4.6 12.8,4.0 13.7,3.8L17.6,3.2C18.1,3.1 18.5,3.5 18.5,4.0V6.4C18.5,7.0 18.1,7.5 17.5,7.7L12.2,9.0",
        ),
    )
}
