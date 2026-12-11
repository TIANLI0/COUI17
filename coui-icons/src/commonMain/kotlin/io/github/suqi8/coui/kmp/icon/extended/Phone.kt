// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Phone: ColorOS `mms_dr_menu_call` (com.android.mms_16.60.10). */
val COUIIcons.Phone: ImageVector
    get() = _phone

private val _phone: ImageVector by lazy {
    outlineVector(
        name = "Phone",
        paths = listOf("M9.4,3.2 H14.6 A2.6,2.6 0 0,1 17.2,5.8 V18.2 A2.6,2.6 0 0,1 14.6,20.8 H9.4 A2.6,2.6 0 0,1 6.8,18.2 V5.8 A2.6,2.6 0 0,1 9.4,3.2 Z M10.4,17.4 H13.6"),
    )
}
