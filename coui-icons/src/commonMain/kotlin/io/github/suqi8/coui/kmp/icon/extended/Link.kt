// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Link: ColorOS `drawable/ic_urllink_calendar` (com.coloros.calendar_17.6.20). */
val COUIIcons.Link: ImageVector
    get() = _link

private val _link: ImageVector by lazy {
    outlineVector(
        name = "Link",
        paths = listOf("M9.6,14.4 L14.4,9.6 M11.0,7.2 L12.6,5.6 C14.2,4.0 16.8,4.0 18.4,5.6 C20.0,7.2 20.0,9.8 18.4,11.4 L16.8,13.0 M13.0,16.8 L11.4,18.4 C9.8,20.0 7.2,20.0 5.6,18.4 C4.0,16.8 4.0,14.2 5.6,12.6 L7.2,11.0"),
        autoMirror = true,
    )
}
