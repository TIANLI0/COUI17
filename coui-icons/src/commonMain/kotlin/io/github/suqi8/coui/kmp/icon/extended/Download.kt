// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Download: ColorOS `drawable/ic_menu_download_remote_mac` (com.coloros.filemanager_16.12.2). */
val COUIIcons.Download: ImageVector
    get() = _download

private val _download: ImageVector by lazy {
    outlineVector(
        name = "Download",
        paths = listOf("M12,4.4 V14.8 M8.1,11.0 L12,14.9 L15.9,11.0 M4.8,17.0 V18.0 C4.8,19.1 5.6,19.8 6.8,19.8 H17.2 C18.4,19.8 19.2,19.1 19.2,18.0 V17.0"),
        autoMirror = true,
    )
}
