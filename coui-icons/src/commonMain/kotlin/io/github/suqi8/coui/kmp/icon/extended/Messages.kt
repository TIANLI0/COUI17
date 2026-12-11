// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Messages: ColorOS `mms_ic_tab_message_unselected` (com.android.mms_16.60.10). */
val COUIIcons.Messages: ImageVector
    get() = _messages

private val _messages: ImageVector by lazy {
    outlineVector(
        name = "Messages",
        paths = listOf(
            "M5.8,3.8H14.8C16.3,3.8 17.2,4.7 17.2,6.2V12.4C17.2,13.9 16.3,14.8 14.8,14.8H8.2L5.0,17.3C4.4,17.75 3.6,17.3 3.6,16.55V6.2C3.6,4.7 4.5,3.8 5.8,3.8Z",
            "M7.0,7.8H13.8",
            "M7.0,11.0H11.4",
            "M17.2,8.2H18.2C19.5,8.2 20.4,9.1 20.4,10.4V19.5C20.4,20.2 19.6,20.6 19.0,20.15L15.8,17.6H10.8C9.6,17.6 8.8,16.8 8.8,15.6V14.8",
        ),
    )
}
