// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Blocklist: ColorOS `mms_dr_menu_action_add_to_blacklist` (com.android.mms_16.60.10). */
val COUIIcons.Blocklist: ImageVector
    get() = _blocklist

private val _blocklist: ImageVector by lazy {
    outlineVector(
        name = "Blocklist",
        paths = listOf("M3.4,12 A8.6,8.6 0 1,0 20.6,12 A8.6,8.6 0 1,0 3.4,12 Z M6.2,6.2 L17.8,17.8"),
    )
}
