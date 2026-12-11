// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Unlock: ColorOS `note_ic_decrypted_normal` (com.coloros.note_16.7.2). */
val COUIIcons.Unlock: ImageVector
    get() = _unlock

private val _unlock: ImageVector by lazy {
    outlineVector(
        name = "Unlock",
        paths = listOf(
            "M7.8,10.2H16.2A2.8,2.8 0 0,1 19.0,13.0V17.2A2.8,2.8 0 0,1 16.2,20.0H7.8A2.8,2.8 0 0,1 5.0,17.2V13.0A2.8,2.8 0 0,1 7.8,10.2Z",
            "M8.2,10.2V7.6C8.2,5.4 9.9,3.8 12.0,3.8C13.7,3.8 15.1,4.8 15.6,6.3",
            "M12.0,14.2V16.0",
        ),
    )
}
