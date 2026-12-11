// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** RecordingTape: ColorOS `ic_recording_group_normal` (com.coloros.soundrecorder_16.17.8). */
val COUIIcons.RecordingTape: ImageVector
    get() = _recordingTape

private val _recordingTape: ImageVector by lazy {
    outlineVector(
        name = "RecordingTape",
        paths = listOf(
            roundedRectPath(3.4f, 5.2f, 17.2f, 13.6f, 2.8f),
            circlePath(8.2f, 12.0f, 2.3f),
            circlePath(15.8f, 12.0f, 2.3f),
            "M8.2,9.7H15.8",
            "M8.2,14.3H15.8",
        ),
    )
}
