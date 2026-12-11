// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Update: ColorOS `drawable/settings_app_updater_ic_inner` (settings_17.0.0). */
val COUIIcons.Update: ImageVector
    get() = _update

private val _update: ImageVector by lazy {
    outlineVector(
        name = "Update",
        paths = listOf("M3.4,12 A8.6,8.6 0 1,0 20.6,12 A8.6,8.6 0 1,0 3.4,12 Z M12,15.7 V8.3 M8.7,11.5 L12,8.2 L15.3,11.5"),
    )
}
