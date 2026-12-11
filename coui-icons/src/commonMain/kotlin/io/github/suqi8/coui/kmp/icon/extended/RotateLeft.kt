// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** RotateLeft: ColorOS `document_edit_rotation_icon` (com.coloros.ocrscanner_16.3.13). */
val COUIIcons.RotateLeft: ImageVector
    get() = _rotateLeft

private val _rotateLeft: ImageVector by lazy {
    outlineVector(
        name = "RotateLeft",
        paths = listOf(
            "M6.9,10.8C7.5,10.2 8.5,10.2 9.1,10.8L12.0,13.7C12.6,14.3 12.6,15.3 12.0,15.9L9.1,18.8C8.5,19.4 7.5,19.4 6.9,18.8L4.0,15.9C3.4,15.3 3.4,14.3 4.0,13.7Z",
            "M11.4,5.4A7.2,7.2 0 0,1 14.4,19.4",
            "M13.6,3.4L11.1,5.4L13.4,7.7",
        ),
        autoMirror = true,
    )
}
