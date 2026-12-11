// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Reply: ColorOS `ic_chat_bubble_24dp` (settings_17.0.0). */
val COUIIcons.Reply: ImageVector
    get() = _reply

private val _reply: ImageVector by lazy {
    outlineVector(
        name = "Reply",
        paths = listOf("M6.2,4.4 H17.8 C19.55,4.4 20.6,5.45 20.6,7.2 V14.4 C20.6,16.15 19.55,17.2 17.8,17.2 H11.0 L7.0,20.25 C6.4,20.7 5.6,20.25 5.6,19.5 V17.2 C4.2,17.0 3.4,16.0 3.4,14.4 V7.2 C3.4,5.45 4.45,4.4 6.2,4.4 Z M7.8,9.2 H16.2 M7.8,12.6 H13.2"),
        autoMirror = true,
    )
}
