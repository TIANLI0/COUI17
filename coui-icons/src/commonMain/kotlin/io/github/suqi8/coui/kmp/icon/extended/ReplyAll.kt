// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** ReplyAll: ColorOS 17 unified 24dp reply-all icon. */
val COUIIcons.ReplyAll: ImageVector
    get() = _replyAll

private val _replyAll: ImageVector by lazy {
    outlineVector(
        name = "ReplyAll",
        paths = listOf(
            "M6.2,7.2H14.8C16.3,7.2 17.2,8.1 17.2,9.6V14.6C17.2,16.1 16.3,17.0 14.8,17.0H9.8L6.4,19.8C5.8,20.25 5.0,19.8 5.0,19.05V17.0C4.0,16.8 3.4,15.9 3.4,14.6V9.6C3.4,8.1 4.3,7.2 6.2,7.2Z",
            "M7.2,7.2V6.2C7.2,4.7 8.1,3.8 9.6,3.8H18.2C19.7,3.8 20.6,4.7 20.6,6.2V11.4C20.6,12.9 19.7,13.8 18.2,13.8H17.2",
        ),
        autoMirror = true,
    )
}
