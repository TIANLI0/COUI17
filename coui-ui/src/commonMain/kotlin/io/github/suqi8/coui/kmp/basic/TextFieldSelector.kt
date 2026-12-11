// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import io.github.suqi8.coui.kmp.kit.textfield.KitTextFieldSelector

/**
 * Compact inline dropdown trigger designed for a [TextField] `prefix` slot: label text, an
 * animated downward triangle with circular press/expanded feedback, and an optional vertical divider.
 */
@Composable
fun TextFieldSelector(
    text: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDivider: Boolean = true,
    textColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    disabledColor: Color = Color.Unspecified,
    textStyle: TextStyle = TextFieldDefaults.textStyle(TextFieldMode.None),
) {
    KitTextFieldSelector(
        text = text,
        expanded = expanded,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        showDivider = showDivider,
        textColor = textColor,
        indicatorColor = indicatorColor,
        disabledColor = disabledColor,
        textStyle = textStyle,
    )
}
