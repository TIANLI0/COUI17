// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Help: ColorOS `ic_help` (settings_17.0.0). */
val COUIIcons.Help: ImageVector
    get() = _help

private val _help: ImageVector by lazy {
    outlineVector(
        name = "Help",
        paths = listOf(
            circlePath(12.0f, 12.0f, 8.6f),
            "M9.6,9.5C9.6,8.05 10.65,7.1 12.0,7.1C13.45,7.1 14.4,8.0 14.4,9.25C14.4,10.4 13.6,11.0 12.75,11.55C12.2,11.9 12.0,12.35 12.0,13.05V13.5",
            "M12.0,16.4V16.5",
        ),
        autoMirror = true,
    )
}
