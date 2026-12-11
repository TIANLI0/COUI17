// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Play: ColorOS `photoeditorpage_menu_play` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Play: ImageVector
    get() = _play

private val _play: ImageVector by lazy {
    outlineVector(
        name = "Play",
        paths = listOf("M7.5,5.6 C7.5,4.65 8.55,4.08 9.35,4.58 L18.45,10.98 C19.2,11.45 19.2,12.55 18.45,13.02 L9.35,19.42 C8.55,19.92 7.5,19.35 7.5,18.4 Z"),
    )
}
