// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.extended

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.solidVector

/** Recent: ColorOS 17 solid clock paired with Line.History. */
val COUIIcons.Recent: ImageVector
    get() = _recent

private val _recent: ImageVector by lazy {
    val hands = "M12,7.2C12.55,7.2 13,7.65 13,8.2V11.58L15.8,13.28" +
        "C16.27,13.56 16.42,14.16 16.14,14.63C15.86,15.1 15.26,15.25 14.79,14.97" +
        "L11.5,12.98C11.19,12.79 11,12.46 11,12.1V8.2C11,7.65 11.45,7.2 12,7.2Z"
    solidVector(
        name = "Recent",
        path = circlePath(12f, 12f, 9.5f) + hands,
        evenOdd = true,
    )
}
