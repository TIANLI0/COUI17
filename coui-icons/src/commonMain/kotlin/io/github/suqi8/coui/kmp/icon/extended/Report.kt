// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.outlineVector

/** Report: ColorOS `main_intercept` (com.coloros.phonemanager_17.5.3). */
val COUIIcons.Report: ImageVector
    get() = _report

private val _report: ImageVector by lazy {
    outlineVector(
        name = "Report",
        paths = listOf(
            "M12.0,3.4C12.4,3.4 12.8,3.5 13.2,3.7L18.2,5.7C19.2,6.1 19.8,7.0 19.8,8.1V12.4C19.8,16.4 16.7,19.2 12.8,20.8C12.3,21.0 11.7,21.0 11.2,20.8C7.3,19.2 4.2,16.4 4.2,12.4V8.1C4.2,7.0 4.8,6.1 5.8,5.7L10.8,3.7C11.2,3.5 11.6,3.4 12.0,3.4Z",
            "M12.0,8.2V12.4",
            "M12.0,15.6V15.7",
        ),
    )
}
