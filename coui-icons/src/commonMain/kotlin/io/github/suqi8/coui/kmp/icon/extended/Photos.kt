// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Photos: ColorOS `app_ic_tab_photo` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Photos: ImageVector
    get() = _photos

private val _photos: ImageVector by lazy {
    outlineVector(
        name = "Photos",
        paths = listOf("M6.8,4.2 H17.2 A3.2,3.2 0 0,1 20.4,7.4 V16.6 A3.2,3.2 0 0,1 17.2,19.8 H6.8 A3.2,3.2 0 0,1 3.6,16.6 V7.4 A3.2,3.2 0 0,1 6.8,4.2 Z M4.0,16.4 L8.9,11.6 L13.1,15.6 L15.9,12.9 L20.0,16.8 M14.25,8.8 A1.35,1.35 0 1,0 16.95,8.8 A1.35,1.35 0 1,0 14.25,8.8 Z"),
    )
}
