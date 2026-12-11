// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** UploadCloud: ColorOS `drawable/color_tool_menu_ic_upload_cloud` (com.coloros.filemanager_16.12.2). */
val COUIIcons.UploadCloud: ImageVector
    get() = _uploadCloud

private val _uploadCloud: ImageVector by lazy {
    outlineVector(
        name = "UploadCloud",
        paths = listOf("M7.4,18.0 H6.8 C4.6,18.0 3.2,16.6 3.2,14.5 C3.2,12.7 4.4,11.2 6.1,10.9 C6.6,7.9 9.1,5.8 12.1,5.8 C15.1,5.8 17.6,7.9 18.1,10.8 C19.7,11.2 20.8,12.6 20.8,14.4 C20.8,16.5 19.3,18.0 17.2,18.0 H16.6 M12,19.4 V12.0 M9.1,14.7 L12,11.8 L14.9,14.7"),
    )
}
