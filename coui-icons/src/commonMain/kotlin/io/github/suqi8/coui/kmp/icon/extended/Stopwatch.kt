// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Stopwatch: ColorOS `drawable/tab_stopwatch` (com.coloros.alarmclock_16.19.4). */
val COUIIcons.Stopwatch: ImageVector
    get() = _stopwatch

private val _stopwatch: ImageVector by lazy {
    outlineVector(
        name = "Stopwatch",
        paths = listOf("M4.7,13.2 A7.3,7.3 0 1,0 19.3,13.2 A7.3,7.3 0 1,0 4.7,13.2 Z M9.8,3.6 H14.2 M12,13.2 L14.6,10.6"),
    )
}
