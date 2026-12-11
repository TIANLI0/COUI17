// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Layers: ColorOS `de_bottomlayer` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Layers: ImageVector
    get() = _layers

private val _layers: ImageVector by lazy {
    outlineVector(
        name = "Layers",
        paths = listOf(
            "M12.0,4.2L19.8,8.5L12.0,12.8L4.2,8.5Z",
            "M4.2,12.2L12.0,16.5L19.8,12.2",
            "M4.2,15.8L12.0,20.1L19.8,15.8",
        ),
    )
}
