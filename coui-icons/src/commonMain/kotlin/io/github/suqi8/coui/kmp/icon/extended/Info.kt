// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Info: ColorOS `ic_info` (com.coloros.phonemanager_17.5.3). */
val COUIIcons.Info: ImageVector
    get() = _info

private val _info: ImageVector by lazy {
    outlineVector(
        name = "Info",
        paths = listOf("M3.4,12 A8.6,8.6 0 1,0 20.6,12 A8.6,8.6 0 1,0 3.4,12 Z M12,11.2 V16.2 M12,8.1 V8.2"),
    )
}
