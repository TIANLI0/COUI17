// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Favorites: ColorOS `drawable/base_ic_favorite_outline_normal` (com.coloros.gallery3d_16.50.46). */
val COUIIcons.Favorites: ImageVector
    get() = _favorites

private val _favorites: ImageVector by lazy {
    outlineVector(
        name = "Favorites",
        paths = listOf("M12,19.8 C10.4,18.4 3.4,13.7 3.4,9.0 C3.4,6.2 5.6,4.2 8.2,4.2 C9.8,4.2 11.1,5.0 12,6.3 C12.9,5.0 14.2,4.2 15.8,4.2 C18.4,4.2 20.6,6.2 20.6,9.0 C20.6,13.7 13.6,18.4 12,19.8 Z"),
    )
}
