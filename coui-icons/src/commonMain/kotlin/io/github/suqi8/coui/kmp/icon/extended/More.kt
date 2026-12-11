// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.solidVector

/** More: ColorOS `coui_toolbar_menu_icon_more_normal` (settings_17.0.0). */
val COUIIcons.More: ImageVector
    get() = _more

private val _more: ImageVector by lazy {
    solidVector(
        name = "More",
        path = "M10.55,5.5 A1.45,1.45 0 1,0 13.45,5.5 A1.45,1.45 0 1,0 10.55,5.5 Z M10.55,12 A1.45,1.45 0 1,0 13.45,12 A1.45,1.45 0 1,0 10.55,12 Z M10.55,18.5 A1.45,1.45 0 1,0 13.45,18.5 A1.45,1.45 0 1,0 10.55,18.5 Z",
    )
}
