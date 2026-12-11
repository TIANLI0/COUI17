// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Timer: ColorOS `drawable/tab_timer` (com.coloros.alarmclock_16.19.4). */
val COUIIcons.Timer: ImageVector
    get() = _timer

private val _timer: ImageVector by lazy {
    outlineVector(
        name = "Timer",
        paths = listOf(
            "M5.8,3.8H18.2V5.5C18.2,6.8 17.6,8.0 16.6,8.8L12.0,12.0L7.4,8.8C6.4,8.0 5.8,6.8 5.8,5.5V3.8Z",
            "M5.8,20.2H18.2V18.5C18.2,17.2 17.6,16.0 16.6,15.2L12.0,12.0L7.4,15.2C6.4,16.0 5.8,17.2 5.8,18.5V20.2Z",
        ),
    )
}
