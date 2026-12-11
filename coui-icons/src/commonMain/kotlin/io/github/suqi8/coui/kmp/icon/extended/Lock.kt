// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Lock: ColorOS `note_ic_encrypted_normal` (com.coloros.note_16.7.2). */
val COUIIcons.Lock: ImageVector
    get() = _lock

private val _lock: ImageVector by lazy {
    outlineVector(
        name = "Lock",
        paths = listOf("M7.8,10.2 H16.2 A2.8,2.8 0 0,1 19.0,13.0 V17.2 A2.8,2.8 0 0,1 16.2,20.0 H7.8 A2.8,2.8 0 0,1 5.0,17.2 V13.0 A2.8,2.8 0 0,1 7.8,10.2 Z M8.2,10.2 V7.6 C8.2,5.4 9.9,3.8 12,3.8 C14.1,3.8 15.8,5.4 15.8,7.6 V10.2 M12,14.2 V16.0"),
    )
}
