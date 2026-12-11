// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Alarm: ColorOS `drawable/tab_alarm` (com.coloros.alarmclock_16.19.4). */
val COUIIcons.Alarm: ImageVector
    get() = _alarm

private val _alarm: ImageVector by lazy {
    outlineVector(
        name = "Alarm",
        paths = listOf("M4.4,13.0 A7.6,7.6 0 1,0 19.6,13.0 A7.6,7.6 0 1,0 4.4,13.0 Z M5.2,5.6 L7.6,3.8 M18.8,5.6 L16.4,3.8 M12,9.2 V13.0 L14.8,14.6"),
    )
}
