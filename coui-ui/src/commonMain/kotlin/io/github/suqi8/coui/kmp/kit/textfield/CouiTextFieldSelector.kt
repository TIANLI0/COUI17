// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.textfield

// Ported from COUI-Kit (ItosEO/COUI-Kit) coui/src/main/java/com/itos/coui/textfield/TextFieldSelector.kt.

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.kit.effect.couiButtonFeedback
import io.github.suqi8.coui.kmp.kit.theme.CouiIcon
import io.github.suqi8.coui.kmp.kit.theme.CouiTheme

private const val SelectorArrowDurationMillis = 400
private val SelectorArrowEasing = CubicBezierEasing(0.133f, 0f, 0.3f, 1f)
private val SelectorMinHeight = 52.dp
private val SelectorMinWidth = 37.dp
private val SelectorMaxWidth = 105.dp
private val SelectorDividerWidth = 1.dp
private val SelectorDividerHeight = 14.dp

/** Matches Contacts `pb_ic_expander_minimized` centered solid downward triangle inside a 24dp canvas. */
private val SelectorArrow: ImageVector = ImageVector.Builder(
    name = "CouiTextFieldSelectorArrow",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = PathParser().parsePathString(
        "M8.5321,10L15.4679,10C15.7618,10 16,10.2242 16,10.5007C16,10.6145 15.9588,10.7249 15.8832,10.8138" +
            "L12.5191,14.7654C12.2895,15.0352 11.8709,15.0787 11.5842,14.8626C11.546,14.8338 11.5114,14.8013" +
            " 11.4809,14.7654L8.1168,10.8138C7.9331,10.5979 7.9701,10.2828 8.1995,10.1099C8.2938,10.0388" +
            " 8.4112,10 8.5321,10Z",
    ).toNodes(),
    fill = SolidColor(Color.Black),
    pathFillType = PathFillType.EvenOdd,
).build()

@Composable
internal fun KitTextFieldSelector(
    text: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDivider: Boolean = true,
    dark: Boolean = CouiTheme.isDark,
    textColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    disabledColor: Color = Color.Unspecified,
    textStyle: TextStyle = CouiTheme.typography.body,
) {
    val source = remember { MutableInteractionSource() }
    val scheme = CouiTheme.colorSchemeFor(dark)
    val resolvedText = if (textColor.isSpecified) textColor else scheme.onSurface
    val resolvedDisabled = if (disabledColor.isSpecified) disabledColor else scheme.onSurface.copy(alpha = 0.3f)
    val resolvedIndicator = if (indicatorColor.isSpecified) {
        indicatorColor
    } else {
        Color(if (dark) 0x40FFFFFF else 0x29000000)
    }
    val effectiveIndicator = if (enabled) resolvedIndicator else resolvedDisabled
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(SelectorArrowDurationMillis, easing = SelectorArrowEasing),
        label = "couiTextFieldSelectorArrow",
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = SelectorMinHeight)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.DropdownList,
                    onClick = onClick,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = text,
                modifier = Modifier.widthIn(
                    min = SelectorMinWidth,
                    max = SelectorMaxWidth,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = textStyle.copy(color = if (enabled) resolvedText else resolvedDisabled),
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .couiButtonFeedback(dark, source, enabled, hoverLocked = expanded),
                contentAlignment = Alignment.Center,
            ) {
                CouiIcon(
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = arrowRotation },
                    imageVector = SelectorArrow,
                    contentDescription = null,
                    tint = effectiveIndicator,
                )
            }
        }
        if (showDivider) {
            Spacer(
                modifier = Modifier
                    .size(
                        width = SelectorDividerWidth,
                        height = SelectorDividerHeight,
                    )
                    .background(effectiveIndicator),
            )
        }
    }
}
