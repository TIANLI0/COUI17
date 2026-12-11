// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Contacts: ColorOS `ic_edit_go_contact` (com.coloros.calendar_17.6.20). */
val COUIIcons.Contacts: ImageVector
    get() = _contacts

private val _contacts: ImageVector by lazy {
    outlineVector(
        name = "Contacts",
        paths = listOf("M7.6,3.6 H16.4 A3.0,3.0 0 0,1 19.4,6.6 V17.4 A3.0,3.0 0 0,1 16.4,20.4 H7.6 A3.0,3.0 0 0,1 4.6,17.4 V6.6 A3.0,3.0 0 0,1 7.6,3.6 Z M9.65,9.6 A2.35,2.35 0 1,0 14.35,9.6 A2.35,2.35 0 1,0 9.65,9.6 Z M8.2,16.6 C8.7,14.5 10.1,13.5 12,13.5 C13.9,13.5 15.3,14.5 15.8,16.6"),
    )
}
