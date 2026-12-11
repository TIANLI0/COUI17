// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** FileDownloads: ColorOS `drawable/main_category_download_round` (com.coloros.filemanager_16.12.2). */
val COUIIcons.FileDownloads: ImageVector
    get() = _fileDownloads

private val _fileDownloads: ImageVector by lazy {
    outlineVector(
        name = "FileDownloads",
        paths = listOf("M7.2,3.6 H16.8 A3.4,3.4 0 0,1 20.2,7.0 V17 A3.4,3.4 0 0,1 16.8,20.4 H7.2 A3.4,3.4 0 0,1 3.8,17 V7.0 A3.4,3.4 0 0,1 7.2,3.6 Z M12,7.8 V15.2 M8.9,12.3 L12,15.4 L15.1,12.3"),
    )
}
