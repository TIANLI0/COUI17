// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.picker

// Ported from COUI-Kit (ItosEO/COUI-Kit@8a09da4) coui/src/main/java/com/itos/coui/picker/CouiPickerSelectionLines.kt.

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 在整组滚轮内容后绘制选择线；不改变测量、裁剪或输入。
 * 线位于当前绘制区域的中心带，按 Clock / Calendar 的整数像素规则对齐。
 * 对称的垂直 padding 放在此 Modifier 内侧；非对称留白放外侧，避免偏离滚轮中心。
 */
internal fun Modifier.couiPickerSelectionLines(
    color: Color,
    horizontalInset: Dp = 16.dp,
    selectionRadius: Dp = 24.dp,
): Modifier {
    require(horizontalInset.value.isFinite() && horizontalInset >= 0.dp) { "选择线内缩必须是有限非负值" }
    require(selectionRadius.value.isFinite() && selectionRadius >= 0.dp) { "选择带半径必须是有限非负值" }
    return drawBehind {
        val inset = horizontalInset.toPx().toInt().toFloat()
        val half = selectionRadius.toPx().toInt().toFloat()
        val thickness = .33000004.dp.toPx().toInt().coerceAtLeast(1).toFloat()
        repeat(2) { index ->
            val y = (size.height / 2 + if (index == 0) -half else half).toInt().toFloat()
            drawRect(color, Offset(inset, y), Size((size.width - inset * 2).coerceAtLeast(0f), thickness))
        }
    }
}
