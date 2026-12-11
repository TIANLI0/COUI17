// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.messageinput

// Ported from COUI-Kit (ItosEO/COUI-Kit) coui/src/main/java/com/itos/coui/messageinput/MessageInputBar.kt.

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.LocalCouiBackdrop
import io.github.suqi8.coui.kmp.kit.effect.CouiFloatingMaterial
import io.github.suqi8.coui.kmp.kit.effect.CouiFloatingRenderer
import io.github.suqi8.coui.kmp.kit.effect.CouiFloatingSurface
import io.github.suqi8.coui.kmp.kit.effect.LocalCouiContourGlowEnabled
import io.github.suqi8.coui.kmp.kit.effect.couiFloatingSurface
import io.github.suqi8.coui.kmp.kit.effect.isKitRenderEffectSupported
import io.github.suqi8.coui.kmp.kit.effect.isKitSurfaceSupported
import io.github.suqi8.coui.kmp.kit.layout.ConfigureCouiImeWindow
import io.github.suqi8.coui.kmp.kit.shape.CouiCapsuleShape
import io.github.suqi8.coui.kmp.kit.shape.CouiCornerWeight
import io.github.suqi8.coui.kmp.kit.shape.CouiShape
import io.github.suqi8.coui.kmp.kit.theme.CouiIcon
import io.github.suqi8.coui.kmp.kit.theme.CouiTheme
import kotlin.math.min

@Composable
internal fun KitMessageInputBar(
    modifier: Modifier = Modifier,
    state: TextFieldState,
    onSubmit: () -> Unit,
    enabled: Boolean = true,
    dark: Boolean = CouiTheme.isDark,
    backdrop: CouiBackdrop? = LocalCouiBackdrop.current,
    renderer: CouiFloatingRenderer? = null,
    colors: CouiMessageInputBarColors = CouiMessageInputBarDefaults.colors(dark),
    material: CouiFloatingMaterial = CouiMessageInputBarDefaults.material(dark).copy(
        themeTint = CouiTheme.materialTintFor(dark),
    ),
    contourGlowEnabled: Boolean = LocalCouiContourGlowEnabled.current,
    shape: Shape = CouiMessageInputBarDefaults.shape,
    textStyle: TextStyle = TextStyle.Default,
    placeholder: String = "",
    inputTransformation: InputTransformation? = null,
    leadingAction: CouiMessageInputAction? = null,
    trailingAction: CouiMessageInputAction? = null,
    primaryAction: CouiMessageInputAction? = null,
    interactionSource: MutableInteractionSource? = null,
    placeholderStyle: TextStyle = TextStyle.Default,
    placeholderMaxLines: Int = 1,
    placeholderOverflow: TextOverflow = TextOverflow.Ellipsis,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 3),
    themeTint: Color = material.themeTint,
) {
    require(placeholderMaxLines > 0) { "placeholderMaxLines must be greater than 0" }
    ConfigureCouiImeWindow()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val blurEnabled = isBlurEnabled()
    val surfaceSupported = isKitSurfaceSupported() && isKitRenderEffectSupported()
    val activeRenderer = renderer ?: remember(surfaceSupported) {
        if (surfaceSupported) runCatching { CouiFloatingRenderer.standalone() }.getOrNull() else null
    }
    val contour = contourGlowEnabled
    val shadow = CouiMessageInputBarDefaults.shadow(dark, density.density, contour)
    val resolvedMaterial = if (blurEnabled) {
        if (themeTint == material.themeTint) material else material.copy(themeTint = themeTint)
    } else {
        material.copy(
            blurRadius = 0f,
            firstColor = CouiMessageInputBarDefaults.backgroundColor(dark),
            firstBlendMode = BlendMode.SrcOver,
            secondColor = Color.Transparent,
            secondBlendMode = BlendMode.SrcOver,
            themeTint = Color.Transparent,
        )
    }
    val fontScale = density.fontScale
    var multiline by remember(state) { mutableStateOf(false) }
    val textPadding = with(density) {
        val base = CouiMessageInputBarDefaults.textPadding.roundToPx()
        when {
            fontScale <= 1f -> base
            multiline -> (base * fontScale).toInt()
            else -> 0
        }.toDp()
    }
    var ownsFocus by remember { mutableStateOf(false) }
    var boundsSize by remember { mutableStateOf(IntSize.Zero) }
    val contentLayer = rememberGraphicsLayer()
    val leadingVisible = leadingAction != null
    val trailingVisible = trailingAction != null
    val primaryVisible = primaryAction != null
    val leadingPresence by animateFloatAsState(
        targetValue = if (leadingVisible) 1f else 0f,
        animationSpec = tween(CouiMessageInputBarDefaults.actionDurationMillis, easing = FastOutSlowInEasing),
        label = "MessageLeadingAction",
    )
    val trailingPresence by animateFloatAsState(
        targetValue = if (trailingVisible) 1f else 0f,
        animationSpec = tween(CouiMessageInputBarDefaults.actionDurationMillis, easing = FastOutSlowInEasing),
        label = "MessageTrailingAction",
    )
    val primaryPresence by animateFloatAsState(
        targetValue = if (primaryVisible) 1f else 0f,
        animationSpec = tween(CouiMessageInputBarDefaults.actionDurationMillis, easing = FastOutSlowInEasing),
        label = "MessagePrimaryAction",
    )
    val textStart = CouiMessageInputBarDefaults.textStart +
        (CouiMessageInputBarDefaults.textStartWithLeadingAction - CouiMessageInputBarDefaults.textStart) * leadingPresence
    val actionCount = (if (trailingVisible) 1 else 0) + (if (primaryVisible) 1 else 0)
    val textEnd by animateDpAsState(
        targetValue = if (actionCount == 0) {
            CouiMessageInputBarDefaults.textEnd
        } else {
            CouiMessageInputBarDefaults.actionsEnd + CouiMessageInputBarDefaults.actionSize * actionCount +
                CouiMessageInputBarDefaults.actionSpacing * (actionCount - 1) +
                CouiMessageInputBarDefaults.textActionSpacing
        },
        animationSpec = tween(CouiMessageInputBarDefaults.actionDurationMillis, easing = FastOutSlowInEasing),
        label = "MessageTextEnd",
    )
    LaunchedEffect(enabled) {
        if (!enabled && ownsFocus) {
            keyboard?.hide()
            focusManager.clearFocus()
        }
    }
    val contentColor = if (enabled) colors.content else colors.content.copy(alpha = colors.content.alpha * 0.38f)
    val resolvedTextStyle = CouiMessageInputBarDefaults.textStyle().merge(textStyle).copy(color = contentColor)
    val resolvedPlaceholderStyle = CouiMessageInputBarDefaults.placeholderStyle()
        .merge(placeholderStyle)
        .copy(color = colors.hint)
    val fallbackBorderColor = CouiTheme.colorSchemeFor(dark).outlineVariant
    MessageInputBarSurface(
        backdrop = backdrop,
        colors = CouiMessageInputBarDefaults.surfaceColors(dark, blurEnabled && surfaceSupported && activeRenderer != null),
        modifier = modifier,
    ) { surfaceBackdrop ->
        val useFloatingSurface = surfaceSupported && activeRenderer != null
        val radiusPx = with(density) { CouiMessageInputBarDefaults.cornerRadius.toPx() }
        val halfMinPx = min(boundsSize.width, boundsSize.height) * 0.5f
        val useCapsuleCurve = shape === CouiMessageInputBarDefaults.shape &&
            (boundsSize == IntSize.Zero || (boundsSize.width > boundsSize.height && radiusPx >= halfMinPx - 0.5f))
        val effectiveShape = when {
            shape !== CouiMessageInputBarDefaults.shape -> shape
            useCapsuleCurve -> CouiCapsuleShape
            else -> CouiMessageInputBarDefaults.multilineShape
        }
        val surfaceCornerWeight = when {
            effectiveShape === CouiCapsuleShape -> 1f
            effectiveShape is CouiShape -> effectiveShape.cornerWeight
            else -> CouiCornerWeight
        }
        val surfaceCornerRadius = when {
            effectiveShape === CouiCapsuleShape -> null
            effectiveShape is CouiShape -> with(density) { effectiveShape.radius.toPx() }
            else -> radiusPx
        }
        val capsuleModifier = if (useFloatingSurface) {
            Modifier
                .padding(CouiMessageInputBarDefaults.surfacePadding)
                .fillMaxWidth()
                .heightIn(min = CouiMessageInputBarDefaults.minHeight)
                .onSizeChanged { boundsSize = it }
                .couiFloatingSurface(
                    backdrop = surfaceBackdrop,
                    renderer = activeRenderer,
                    material = resolvedMaterial,
                    shadow = shadow,
                    shape = effectiveShape,
                    contentLayer = contentLayer,
                    contourGlowEnabled = contour,
                    foregroundComposition = true,
                    beforeContent = null,
                    useMenuLightEdge = false,
                    sampleDrawnSurfaces = true,
                ) {
                    CouiFloatingSurface(
                        bounds = Rect(Offset.Zero, boundsSize.toSize()),
                        cornerWeight = surfaceCornerWeight,
                        cornerRadius = surfaceCornerRadius,
                    )
                }
        } else {
            val fallbackFill = CouiMessageInputBarDefaults.backgroundColor(dark)
            Modifier
                .padding(CouiMessageInputBarDefaults.surfacePadding)
                .fillMaxWidth()
                .heightIn(min = CouiMessageInputBarDefaults.minHeight)
                .onSizeChanged { boundsSize = it }
                .clip(effectiveShape)
                .background(fallbackFill)
                .then(
                    if (contour) {
                        Modifier.drawWithCache {
                            val outline = effectiveShape.createOutline(size, layoutDirection, this)
                            val strokePx = 0.5.dp.toPx()
                            onDrawWithContent {
                                drawContent()
                                drawOutline(
                                    outline = outline,
                                    color = fallbackBorderColor,
                                    style = Stroke(width = strokePx),
                                )
                            }
                        }
                    } else {
                        Modifier
                    },
                )
        }
        val contentRecordModifier = if (useFloatingSurface) {
            Modifier.drawWithContent { contentLayer.record { this@drawWithContent.drawContent() } }
        } else {
            Modifier
        }
        Box(capsuleModifier) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .then(contentRecordModifier)
                    .clip(effectiveShape),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = textStart, end = textEnd)
                        .heightIn(min = CouiMessageInputBarDefaults.minHeight),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        state = state,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { ownsFocus = it.hasFocus },
                        enabled = enabled,
                        textStyle = resolvedTextStyle,
                        interactionSource = interactionSource,
                        cursorBrush = SolidColor(colors.cursor),
                        inputTransformation = inputTransformation,
                        lineLimits = lineLimits,
                        onTextLayout = { result -> multiline = (result()?.lineCount ?: 1) > 1 },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        onKeyboardAction = { if (enabled) onSubmit() },
                        decorator = { field ->
                            Box(
                                Modifier.heightIn(min = CouiMessageInputBarDefaults.minHeight),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Box(Modifier.fillMaxWidth().padding(vertical = textPadding)) { field() }
                                if (state.text.isEmpty() && placeholder.isNotEmpty()) {
                                    BasicText(
                                        text = placeholder,
                                        modifier = Modifier.graphicsLayer {
                                            translationY = CouiMessageInputBarDefaults.placeholderOffsetY.toPx()
                                        },
                                        style = resolvedPlaceholderStyle,
                                        maxLines = placeholderMaxLines,
                                        overflow = placeholderOverflow,
                                    )
                                }
                            }
                        },
                    )
                }
                // Clip region follows text padding on the same frame so exiting icons never overlap input text.
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .width(textStart)
                        .height(CouiMessageInputBarDefaults.minHeight)
                        .clipToBounds(),
                ) {
                    MessageAction(
                        action = leadingAction,
                        color = colors.content,
                        enabled = enabled,
                        visible = leadingVisible,
                        presence = leadingPresence,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .wrapContentSize(Alignment.BottomStart, unbounded = true)
                            .padding(
                                start = CouiMessageInputBarDefaults.leadingActionStart,
                                bottom = CouiMessageInputBarDefaults.leadingActionBottom,
                            )
                            .size(CouiMessageInputBarDefaults.leadingActionSize),
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .width(textEnd)
                        .height(CouiMessageInputBarDefaults.minHeight)
                        .clipToBounds(),
                ) {
                    MessageAction(
                        action = trailingAction,
                        color = colors.content,
                        enabled = enabled,
                        visible = trailingVisible,
                        presence = trailingPresence,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                            .padding(
                                end = CouiMessageInputBarDefaults.actionsEnd,
                                bottom = CouiMessageInputBarDefaults.actionsBottom,
                            )
                            .offset(
                                x = -(CouiMessageInputBarDefaults.actionSize + CouiMessageInputBarDefaults.actionSpacing) * primaryPresence,
                            )
                            .size(CouiMessageInputBarDefaults.actionSize),
                    )
                    MessageAction(
                        action = primaryAction,
                        color = colors.content,
                        enabled = enabled,
                        visible = primaryVisible,
                        presence = primaryPresence,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                            .padding(
                                end = CouiMessageInputBarDefaults.actionsEnd,
                                bottom = CouiMessageInputBarDefaults.actionsBottom,
                            )
                            .size(CouiMessageInputBarDefaults.actionSize),
                        pressedColor = colors.pressedIcon,
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageAction(
    action: CouiMessageInputAction?,
    color: Color,
    enabled: Boolean,
    visible: Boolean,
    presence: Float,
    modifier: Modifier = Modifier,
    pressedColor: Color = color,
) {
    var retainedAction by remember { mutableStateOf(action) }
    val displayedAction = action ?: retainedAction
    SideEffect { retainedAction = if (visible || presence > 0f) displayedAction else null }
    if (displayedAction == null || (!visible && presence == 0f)) return
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val actionEnabled = enabled && displayedAction.enabled
    val interactionModifier = if (visible) {
        Modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = actionEnabled,
                role = Role.Button,
                onClick = displayedAction.onClick,
            )
            .semantics { contentDescription = displayedAction.contentDescription }
    } else {
        Modifier.clearAndSetSemantics {}
    }
    val tint = if (!actionEnabled) {
        color.copy(alpha = color.alpha * 0.38f)
    } else if (pressed) {
        pressedColor
    } else {
        color
    }
    Box(modifier.then(interactionModifier), contentAlignment = Alignment.Center) {
        CouiIcon(
            modifier = Modifier
                .size(CouiMessageInputBarDefaults.iconSize)
                .graphicsLayer {
                    alpha = presence
                    scaleX = CouiMessageInputBarDefaults.hiddenIconScale +
                        (1f - CouiMessageInputBarDefaults.hiddenIconScale) * presence
                    scaleY = scaleX
                },
            painter = displayedAction.icon,
            contentDescription = null,
            tint = tint,
        )
    }
}
