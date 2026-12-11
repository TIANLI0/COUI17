// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.LocalCouiBackdrop
import io.github.suqi8.coui.kmp.kit.effect.LocalCouiContourGlowEnabled
import io.github.suqi8.coui.kmp.kit.layout.rememberKitCouiImeInsets
import io.github.suqi8.coui.kmp.kit.messageinput.CouiMessageInputAction
import io.github.suqi8.coui.kmp.kit.messageinput.CouiMessageInputBarColors
import io.github.suqi8.coui.kmp.kit.messageinput.CouiMessageInputBarDefaults
import io.github.suqi8.coui.kmp.kit.messageinput.KitMessageInputBar
import io.github.suqi8.coui.kmp.kit.theme.CouiTheme
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Icon action displayed inside a [MessageInputBar] slot (leading, trailing, or primary send).
 */
@Immutable
data class MessageInputAction(
    val icon: Painter,
    val contentDescription: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

/**
 * Color roles for [MessageInputBar].
 */
@Immutable
data class MessageInputBarColors(
    val content: Color,
    val hint: Color,
    val cursor: Color,
    val pressedIcon: Color,
)

/**
 * Default metrics and colors for [MessageInputBar].
 */
object MessageInputBarDefaults {
    /** Capsule corner radius (24dp). */
    val CornerRadius = CouiMessageInputBarDefaults.cornerRadius

    /** Minimum capsule height (50dp). */
    val MinHeight = CouiMessageInputBarDefaults.minHeight

    /** Padding around the floating capsule inside its gradient scrim container. */
    val SurfacePadding: PaddingValues = CouiMessageInputBarDefaults.surfacePadding

    /** Resolves theme-adaptive [MessageInputBarColors] for [MessageInputBar]. */
    @Composable
    fun colors(): MessageInputBarColors {
        val kitColors = CouiMessageInputBarDefaults.colors()
        val primary = COUITheme.colorScheme.primary
        return MessageInputBarColors(
            content = kitColors.content,
            hint = kitColors.hint,
            cursor = primary,
            pressedIcon = kitColors.pressedIcon,
        )
    }
}

/**
 * Window-scoped bottom IME [WindowInsets] suited for pages hosting a bottom [MessageInputBar].
 *
 * Configures `SOFT_INPUT_ADJUST_RESIZE` on Android host `Activity` windows while active and retains
 * focus stability across multi-window transitions.
 */
@Composable
fun rememberCouiImeInsets(): WindowInsets = rememberKitCouiImeInsets()

/**
 * Floating translucent capsule bottom message input bar backed by the COUI floating glass surface
 * renderer when supported, with automatic solid-pill fallback when blur is off or unsupported.
 *
 * Suitable for comment/reply composers over scrollable feeds and modal bottom sheets.
 */
@Composable
fun MessageInputBar(
    state: TextFieldState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: Backdrop? = LocalBackdrop.current,
    colors: MessageInputBarColors = MessageInputBarDefaults.colors(),
    contourGlowEnabled: Boolean = LocalCouiContourGlowEnabled.current,
    textStyle: TextStyle = TextStyle.Default,
    placeholder: String = "",
    inputTransformation: InputTransformation? = null,
    leadingAction: MessageInputAction? = null,
    trailingAction: MessageInputAction? = null,
    primaryAction: MessageInputAction? = null,
    interactionSource: MutableInteractionSource? = null,
    placeholderStyle: TextStyle = TextStyle.Default,
    placeholderMaxLines: Int = 1,
    placeholderOverflow: TextOverflow = TextOverflow.Ellipsis,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 3),
    themeTint: Color = Color.Transparent,
) {
    val density = LocalDensity.current
    val ambientCouiBackdrop = LocalCouiBackdrop.current
    val resolvedCouiBackdrop = ambientCouiBackdrop
        ?: backdrop?.let { remember(it, density) { CouiBackdrop(it, density) } }
    resolvedCouiBackdrop?.RetainWhileComposed()

    val dark = CouiTheme.isDark
    val kitColors = CouiMessageInputBarColors(
        content = colors.content,
        hint = colors.hint,
        cursor = colors.cursor,
        pressedIcon = colors.pressedIcon,
    )
    KitMessageInputBar(
        modifier = modifier,
        state = state,
        onSubmit = onSubmit,
        enabled = enabled,
        dark = dark,
        backdrop = resolvedCouiBackdrop,
        colors = kitColors,
        material = CouiMessageInputBarDefaults.material(dark).copy(
            themeTint = if (themeTint != Color.Transparent) themeTint else CouiTheme.materialTintFor(dark),
        ),
        contourGlowEnabled = contourGlowEnabled,
        textStyle = textStyle,
        placeholder = placeholder,
        inputTransformation = inputTransformation,
        leadingAction = leadingAction?.toKitAction(),
        trailingAction = trailingAction?.toKitAction(),
        primaryAction = primaryAction?.toKitAction(),
        interactionSource = interactionSource,
        placeholderStyle = placeholderStyle,
        placeholderMaxLines = placeholderMaxLines,
        placeholderOverflow = placeholderOverflow,
        lineLimits = lineLimits,
        themeTint = themeTint,
    )
}

/**
 * Value-based overload of [MessageInputBar] for hosts managing draft text as a [String].
 */
@Composable
fun MessageInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: Backdrop? = LocalBackdrop.current,
    colors: MessageInputBarColors = MessageInputBarDefaults.colors(),
    contourGlowEnabled: Boolean = LocalCouiContourGlowEnabled.current,
    textStyle: TextStyle = TextStyle.Default,
    placeholder: String = "",
    inputTransformation: InputTransformation? = null,
    leadingAction: MessageInputAction? = null,
    trailingAction: MessageInputAction? = null,
    primaryAction: MessageInputAction? = null,
    interactionSource: MutableInteractionSource? = null,
    placeholderStyle: TextStyle = TextStyle.Default,
    placeholderMaxLines: Int = 1,
    placeholderOverflow: TextOverflow = TextOverflow.Ellipsis,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 3),
    themeTint: Color = Color.Transparent,
) {
    val state = rememberTextFieldState(initialText = value)
    val latestOnValueChange = rememberUpdatedState(onValueChange)
    val latestValue = rememberUpdatedState(value)
    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.edit { replace(0, length, value) }
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .collect { current ->
                if (current != latestValue.value) {
                    latestOnValueChange.value(current)
                }
            }
    }
    MessageInputBar(
        state = state,
        onSubmit = onSubmit,
        modifier = modifier,
        enabled = enabled,
        backdrop = backdrop,
        colors = colors,
        contourGlowEnabled = contourGlowEnabled,
        textStyle = textStyle,
        placeholder = placeholder,
        inputTransformation = inputTransformation,
        leadingAction = leadingAction,
        trailingAction = trailingAction,
        primaryAction = primaryAction,
        interactionSource = interactionSource,
        placeholderStyle = placeholderStyle,
        placeholderMaxLines = placeholderMaxLines,
        placeholderOverflow = placeholderOverflow,
        lineLimits = lineLimits,
        themeTint = themeTint,
    )
}

private fun MessageInputAction.toKitAction(): CouiMessageInputAction = CouiMessageInputAction(
    icon = icon,
    contentDescription = contentDescription,
    onClick = onClick,
    enabled = enabled,
)
