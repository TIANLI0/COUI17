// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.solidVector

/** NotesFill: ColorOS `drawable/color_menu_ic_note_pressed` (com.coloros.note_16.7.2). */
val COUIIcons.NotesFill: ImageVector
    get() = _notesFill

private val _notesFill: ImageVector by lazy {
    solidVector(
        name = "NotesFill",
        path = "M6.6,3.8H17.0A3.2,3.2 0 0,1 20.2,7.0V17.4A3.2,3.2 0 0,1 17.0,20.6H6.6A3.2,3.2 0 0,1 3.4,17.4V7.0A3.2,3.2 0 0,1 6.6,3.8Z" +
            "M7.25,8.2H9.75A0.85,0.85 0 0,1 10.6,9.05V9.05A0.85,0.85 0 0,1 9.75,9.9H7.25A0.85,0.85 0 0,1 6.4,9.05V9.05A0.85,0.85 0 0,1 7.25,8.2Z" +
            "M7.25,15.2H13.75A0.85,0.85 0 0,1 14.6,16.05V16.05A0.85,0.85 0 0,1 13.75,16.9H7.25A0.85,0.85 0 0,1 6.4,16.05V16.05A0.85,0.85 0 0,1 7.25,15.2Z" +
            "M17.6,6.0L18.4,6.8C18.8,7.2 18.8,7.8 18.4,8.2L13.4,13.2L10.8,13.7L11.3,11.1L16.2,6.0C16.6,5.6 17.2,5.6 17.6,6.0Z",
        evenOdd = true,
    )
}
