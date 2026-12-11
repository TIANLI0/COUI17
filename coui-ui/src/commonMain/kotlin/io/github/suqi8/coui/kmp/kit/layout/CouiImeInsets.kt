// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.layout

// Ported from COUI-Kit (ItosEO/COUI-Kit) coui/src/main/java/com/itos/coui/layout/CouiImeInsets.kt.

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/**
 * Bottom IME insets for the active window, retaining only downward updates while unfocused
 * so a keyboard in another window cannot push up the current screen.
 */
@Composable
internal fun rememberKitCouiImeInsets(): WindowInsets {
    ConfigureCouiImeWindow()
    val ime = WindowInsets.ime
    val windowInfo = LocalWindowInfo.current
    return remember(ime, windowInfo) { FocusRetainedImeInsets(ime, windowInfo) }
}

@Composable
internal expect fun ConfigureCouiImeWindow()

private class FocusRetainedImeInsets(
    private val ime: WindowInsets,
    private val windowInfo: WindowInfo,
) : WindowInsets {
    private var bottom = 0

    override fun getLeft(density: Density, layoutDirection: LayoutDirection): Int = 0

    override fun getTop(density: Density): Int = 0

    override fun getRight(density: Density, layoutDirection: LayoutDirection): Int = 0

    override fun getBottom(density: Density): Int {
        val currentBottom = ime.getBottom(density)
        bottom = if (windowInfo.isWindowFocused) currentBottom else minOf(bottom, currentBottom)
        return bottom
    }
}
