// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Promotions: ColorOS 17 unified 24dp megaphone icon. */
val COUIIcons.Promotions: ImageVector
    get() = _promotions

private val _promotions: ImageVector by lazy {
    outlineVector(
        name = "Promotions",
        paths = listOf(
            "M4.0,10.6C4.0,9.3 4.9,8.4 6.2,8.4H9.4L17.6,4.4C18.5,3.95 19.5,4.6 19.5,5.6V17.2C19.5,18.2 18.5,18.85 17.6,18.4L9.4,14.4H6.2C4.9,14.4 4.0,13.5 4.0,12.2Z",
            "M7.2,14.4L8.6,19.4C8.8,20.1 9.5,20.5 10.2,20.3C10.9,20.1 11.3,19.4 11.1,18.7L9.8,14.4",
        ),
    )
}
