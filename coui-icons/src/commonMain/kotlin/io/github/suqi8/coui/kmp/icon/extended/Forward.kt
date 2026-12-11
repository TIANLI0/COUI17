// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Forward: ColorOS `mms_dr_menu_forward` (com.android.mms_16.60.10). */
val COUIIcons.Forward: ImageVector
    get() = _forward

private val _forward: ImageVector by lazy {
    outlineVector(
        name = "Forward",
        paths = listOf(
            "M18.6,12.6V17.2C18.6,19.1 17.5,20.2 15.6,20.2H6.8C4.9,20.2 3.8,19.1 3.8,17.2V8.4C3.8,6.5 4.9,5.4 6.8,5.4H11.4",
            "M14.8,3.8H20.2V9.2",
            "M20.2,3.8L11.6,12.4",
        ),
        autoMirror = true,
    )
}
