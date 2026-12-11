// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Settings: ColorOS `menu_settings_icon_normal` (settings_17.0.0). */
val COUIIcons.Settings: ImageVector
    get() = _settings

private val _settings: ImageVector by lazy {
    outlineVector(
        name = "Settings",
        paths = listOf("M9.05,12 A2.95,2.95 0 1,0 14.95,12 A2.95,2.95 0 1,0 9.05,12 Z M10.35,3.7 C11.4,3.45 12.6,3.45 13.65,3.7 L14.15,5.55 C14.85,5.78 15.5,6.14 16.06,6.62 L17.92,6.08 C18.72,6.84 19.32,7.86 19.64,9.02 L18.24,10.38 C18.34,10.92 18.38,11.46 18.38,12 C18.38,12.54 18.34,13.08 18.24,13.62 L19.64,14.98 C19.32,16.14 18.72,17.16 17.92,17.92 L16.06,17.38 C15.5,17.86 14.85,18.22 14.15,18.45 L13.65,20.3 C12.6,20.55 11.4,20.55 10.35,20.3 L9.85,18.45 C9.15,18.22 8.5,17.86 7.94,17.38 L6.08,17.92 C5.28,17.16 4.68,16.14 4.36,14.98 L5.76,13.62 C5.66,13.08 5.62,12.54 5.62,12 C5.62,11.46 5.66,10.92 5.76,10.38 L4.36,9.02 C4.68,7.86 5.28,6.84 6.08,6.08 L7.94,6.62 C8.5,6.14 9.15,5.78 9.85,5.55 Z"),
    )
}
