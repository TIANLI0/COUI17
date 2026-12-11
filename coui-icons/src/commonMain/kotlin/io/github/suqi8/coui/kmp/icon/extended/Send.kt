// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Send: ColorOS `agent_input_ic_send_enable_normal` (com.android.mms_16.60.10). */
val COUIIcons.Send: ImageVector
    get() = _send

private val _send: ImageVector by lazy {
    outlineVector(
        name = "Send",
        paths = listOf("M20.2,4.3 L10.8,13.7 M20.2,4.3 L14.2,19.8 C13.9,20.5 12.9,20.5 12.6,19.8 L10.2,14.2 L4.2,11.4 C3.5,11.1 3.5,10.1 4.2,9.8 L20.2,4.3 Z"),
        autoMirror = true,
    )
}
