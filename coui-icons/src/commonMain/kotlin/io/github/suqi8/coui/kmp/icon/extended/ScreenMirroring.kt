// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** ScreenMirroring: ColorOS `icon_chip_screencast` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.ScreenMirroring: ImageVector
    get() = _screenMirroring

private val _screenMirroring: ImageVector by lazy {
    outlineVector(
        name = "ScreenMirroring",
        paths = listOf(
            "M6.0,15.8C4.3,15.8 3.4,14.9 3.4,13.2V7.0C3.4,5.3 4.3,4.4 6.0,4.4H18.0C19.7,4.4 20.6,5.3 20.6,7.0V13.2C20.6,14.9 19.7,15.8 18.0,15.8",
            "M8.2,12.0C10.3,9.9 13.7,9.9 15.8,12.0",
            "M6.2,9.6C9.4,6.4 14.6,6.4 17.8,9.6",
            "M7.6,19.6L11.3,15.6C11.7,15.2 12.3,15.2 12.7,15.6L16.4,19.6H7.6Z",
        ),
    )
}
