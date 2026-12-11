// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Image: ColorOS `ic_toolbox_opt_photo` (com.coloros.phonemanager_17.5.3). */
val COUIIcons.Image: ImageVector
    get() = _image

private val _image: ImageVector by lazy {
    outlineVector(
        name = "Image",
        paths = listOf(
            roundedRectPath(3.6f, 4.2f, 16.8f, 15.6f, 3.2f),
            "M4.0,16.4L8.9,11.6L13.1,15.6L15.9,12.9L20.0,16.8",
            circlePath(15.6f, 8.8f, 1.35f),
        ),
    )
}
