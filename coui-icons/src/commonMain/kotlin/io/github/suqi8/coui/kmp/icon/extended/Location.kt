// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Location: ColorOS `ic_event_location` (com.coloros.calendar_17.6.20). */
val COUIIcons.Location: ImageVector
    get() = _location

private val _location: ImageVector by lazy {
    outlineVector(
        name = "Location",
        paths = listOf(
            "M12.0,20.6C12.0,20.6 18.4,14.7 18.4,9.8C18.4,6.27 15.53,3.4 12.0,3.4C8.47,3.4 5.6,6.27 5.6,9.8C5.6,14.7 12.0,20.6 12.0,20.6Z",
            circlePath(12.0f, 9.8f, 2.5f),
        ),
    )
}
