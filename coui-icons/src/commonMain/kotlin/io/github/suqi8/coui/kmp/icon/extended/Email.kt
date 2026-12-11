// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Email: ColorOS `ic_email_calendar` (com.coloros.calendar_17.6.20). */
val COUIIcons.Email: ImageVector
    get() = _email

private val _email: ImageVector by lazy {
    outlineVector(
        name = "Email",
        paths = listOf("M6.4,4.8 H17.6 A3.2,3.2 0 0,1 20.8,8.0 V16.0 A3.2,3.2 0 0,1 17.6,19.2 H6.4 A3.2,3.2 0 0,1 3.2,16.0 V8.0 A3.2,3.2 0 0,1 6.4,4.8 Z M4.2,6.6 L10.75,11.75 C11.48,12.32 12.52,12.32 13.25,11.75 L19.8,6.6"),
        autoMirror = true,
    )
}
