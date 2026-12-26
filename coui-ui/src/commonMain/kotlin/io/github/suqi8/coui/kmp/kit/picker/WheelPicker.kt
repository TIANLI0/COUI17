// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.picker

// Ported from COUI-Kit (ItosEO/COUI-Kit@8a09da4) coui/src/main/java/com/itos/coui/picker/WheelPicker.kt.

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.github.suqi8.coui.kmp.basic.NumberPickerDefaults
import io.github.suqi8.coui.kmp.kit.input.isCouiTouchCancelled
import io.github.suqi8.coui.kmp.kit.theme.CouiTheme
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** 滚轮普通项和选中项配色；禁用透明度由宿主通过 [CouiWheelColors] 传入。 */
@Immutable
internal data class CouiWheelColors(val normal: Color, val focus: Color)

internal object CouiPickerDefaults {
    @Composable
    fun wheelColors(dark: Boolean = CouiTheme.isDark): CouiWheelColors {
        val theme = CouiTheme.colorSchemeFor(dark)
        return CouiWheelColors(theme.onSurface.copy(alpha = if (dark) .30f else .26f), theme.onSurface)
    }

    val height = 135.dp
    val columnWidth = 62.dp
    val padding = 12.dp
    val dateYearWidth = 76.dp
    val dateMonthWidth = 96.dp
}

/**
 * 可装配数值滚轮（跨平台 KMP 版本）；受控 value，每次跨项提交，CANCEL 只吸附当前项、不产生额外点击。
 * 使用双裁剪区放大镜渲染：选中带 `[center - 24dp, center + 24dp]` 内以 [focusTextSize] 与高对比度绘制，
 * 选中带外以 [textSize] 与次要色绘制，中心无背景阴影。
 */
@Composable
internal fun WheelPicker(
    modifier: Modifier = Modifier,
    value: Int,
    onValueChange: (Int) -> Unit,
    valueRange: IntRange,
    label: String,
    dark: Boolean = CouiTheme.isDark,
    enabled: Boolean = true,
    wrap: Boolean = true,
    visibleItemCount: Int = 3,
    itemHeight: Dp = NumberPickerDefaults.ItemHeight,
    textSize: Dp = 16.dp,
    focusTextSize: Dp = 20.dp,
    diffusion: Dp = 0.dp,
    verticalFading: Boolean = false,
    textStyle: TextStyle = COUITheme.textStyles.title3,
    repeatIntervalMillis: Long = 300,
    ignoreValue: Int? = null,
    formatter: (Int) -> String = Int::toString,
    colors: CouiWheelColors = CouiPickerDefaults.wheelColors(dark),
    visualWidth: Dp = Dp.Unspecified,
    visualAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    onStepFeedback: (velocity: Float) -> Unit = {},
    onScrollingStop: (() -> Unit)? = null,
) {
    require(!valueRange.isEmpty()) { "valueRange must not be empty" }
    require(visibleItemCount >= 3 && visibleItemCount % 2 == 1) {
        "visibleItemCount must be odd and at least 3, but was $visibleItemCount"
    }
    require(textSize.value > 0f && focusTextSize.value > 0f)
    require(repeatIntervalMillis > 0L)
    require(diffusion.value >= 0f)
    require(!visualWidth.isSpecified || (visualWidth.value.isFinite() && visualWidth > 0.dp))

    val coercedValue = value.coerceIn(valueRange)
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val callback by rememberUpdatedState(onValueChange)
    val stepFeedback by rememberUpdatedState(onStepFeedback)
    val stopCallback by rememberUpdatedState(onScrollingStop)

    val normalPx = with(density) { textSize.roundToPx().coerceAtLeast(1) }
    val defaultHeightPx = with(density) { (itemHeight * visibleItemCount).roundToPx().coerceAtLeast(1) }
    val spread = with(density) { diffusion.toPx().toInt().toFloat() }
    var measuredHeight by remember(density, itemHeight, visibleItemCount) { mutableIntStateOf(defaultHeightPx) }

    // Clock / Picker 使用实测高度生成像素步长，保持触摸、动画和 Canvas 的同一几何。
    val row = normalPx + (measuredHeight - visibleItemCount * normalPx).coerceAtLeast(0) / visibleItemCount
    val rangeSize = valueRange.last.toLong() - valueRange.first.toLong() + 1L
    val semanticSteps = (rangeSize - 2L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    val motion = remember(valueRange, wrap, visibleItemCount, normalPx, spread, density.density) {
        CouiWheelMotion(
            density = density.density,
            scope = scope,
            initial = coercedValue,
            range = valueRange,
            wrap = wrap,
            visibleItemCount = visibleItemCount,
            step = row.toFloat(),
            diffusion = spread,
        )
    }
    val repeatJob = remember { mutableStateOf<Job?>(null) }

    SideEffect {
        motion.onChange = { next -> callback(next) }
        motion.onStepFeedback = { velocity -> stepFeedback(velocity) }
        motion.sync(coercedValue)
        if (!enabled) motion.reset(coercedValue)
    }
    LaunchedEffect(coercedValue, motion.value, motion.busy) {
        withFrameNanos { }
        motion.reconcile(coercedValue)
    }
    var hasScrolled by remember { mutableStateOf(false) }
    LaunchedEffect(motion.busy) {
        if (motion.busy) {
            hasScrolled = true
        } else if (hasScrolled) {
            hasScrolled = false
            stopCallback?.invoke()
        }
    }
    DisposableEffect(motion) { onDispose { motion.dispose() } }

    val textMeasurer = rememberTextMeasurer(cacheSize = 64)
    val baseWeight = textStyle.fontWeight ?: FontWeight.Medium
    val normalStyle = remember(textStyle, textSize, baseWeight, density) {
        textStyle.copy(
            fontSize = with(density) { textSize.toSp() },
            fontWeight = baseWeight,
            lineHeight = TextUnit.Unspecified,
        )
    }
    val focusStyle = remember(textStyle, focusTextSize, baseWeight, density) {
        textStyle.copy(
            fontSize = with(density) { focusTextSize.toSp() },
            fontWeight = baseWeight,
            lineHeight = TextUnit.Unspecified,
        )
    }
    val normalColor = colors.normal
    val focusColor = colors.focus
    val halfVisible = visibleItemCount / 2

    val mask = if (verticalFading) {
        Modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                if (size.height <= 0f) return@drawWithContent
                val edge = (((size.height.toInt() - normalPx) / 2) * .9f / size.height).coerceIn(0f, .5f)
                drawRect(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        edge to Color.White,
                        (1f - edge) to Color.White,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
    } else {
        Modifier
    }

    Canvas(
        modifier
            .height(itemHeight * visibleItemCount)
            .onSizeChanged {
                val nextStep = normalPx + (it.height - visibleItemCount * normalPx).coerceAtLeast(0) / visibleItemCount
                if (motion.step != nextStep.toFloat()) {
                    repeatJob.value?.cancel()
                    repeatJob.value = null
                    motion.resize(nextStep.toFloat())
                }
                measuredHeight = it.height
            }
            .clipToBounds()
            .then(mask)
            .progressSemantics(
                value = motion.value.toFloat(),
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                steps = semanticSteps,
            )
            .semantics {
                contentDescription = label
                stateDescription = formatter(motion.value)
                if (!enabled) disabled()
                setProgress { next ->
                    if (!enabled || !next.isFinite()) {
                        false
                    } else {
                        val target = next.roundToInt().coerceIn(valueRange)
                        motion.stop()
                        callback(target)
                        true
                    }
                }
                scrollBy { _, vertical ->
                    if (!enabled) {
                        false
                    } else {
                        val direction = if (vertical > 0f) -1 else 1
                        val next = motion.display(direction) ?: return@scrollBy false
                        motion.stop()
                        callback(next)
                        true
                    }
                }
            }
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    val direction = when (event.key) {
                        Key.DirectionUp -> -1
                        Key.DirectionDown -> 1
                        else -> 0
                    }
                    if (direction == 0 || !motion.canStep(direction)) {
                        false
                    } else {
                        repeatJob.value?.cancel()
                        repeatJob.value = null
                        motion.keyboardStep(direction)
                    }
                }
            }
            .focusable(enabled)
            .pointerInput(motion, enabled, row, visibleItemCount) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    motion.begin()
                    val tracker = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
                    var dragging = false
                    var finished = false
                    var longPressed = false
                    val centerTop = size.height / 2f - size.height / (visibleItemCount * 2f)
                    val centerBottom = size.height / 2f + size.height / (visibleItemCount * 2f)
                    val direction = when {
                        down.position.y < centerTop -> -1
                        down.position.y > centerBottom -> 1
                        else -> 0
                    }
                    val repeat = scope.launch {
                        if (direction != 0) {
                            delay(viewConfiguration.longPressTimeoutMillis)
                            longPressed = true
                            while (true) {
                                motion.tap(direction)
                                delay(repeatIntervalMillis)
                            }
                        }
                    }
                    repeatJob.value = repeat
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (event.isCouiTouchCancelled() || (pointer.isConsumed && pointer.pressed)) break
                            tracker.addPosition(pointer.uptimeMillis, pointer.position)
                            if (!dragging && abs(pointer.position.y - down.position.y) > viewConfiguration.touchSlop) {
                                dragging = true
                                repeat.cancel()
                                motion.beginDrag()
                            } else if (dragging && pointer.pressed) {
                                motion.drag(pointer.position.y - pointer.previousPosition.y)
                            }
                            pointer.consume()
                            if (!pointer.pressed) {
                                repeat.cancel()
                                val nearDown = abs(pointer.position.y - down.position.y) < viewConfiguration.touchSlop
                                if (dragging && !(nearDown && direction != 0 && !longPressed)) {
                                    motion.end(tracker.calculateVelocity().y, false)
                                } else if (!longPressed && direction != 0) {
                                    motion.tap(direction)
                                    motion.releaseTap()
                                } else {
                                    motion.releaseTap()
                                }
                                finished = true
                                break
                            }
                        }
                    } finally {
                        repeat.cancel()
                        if (repeatJob.value === repeat) repeatJob.value = null
                        if (!finished) motion.end(0f, true)
                    }
                }
            },
    ) {
        val center = size.height / 2f
        val band = NumberPickerDefaults.SelectionDividerRadius.toPx() + spread
        val visual = if (visualWidth.isSpecified) visualWidth.toPx().coerceAtMost(size.width) else size.width
        val left = visualAlignment.align(visual.roundToInt(), size.width.roundToInt(), layoutDirection).toFloat()
        val ignoreScale = (textSize / focusTextSize).coerceIn(0.1f, 2f)

        for (relative in -(halfVisible + 1)..(halfVisible + 1)) {
            val number = motion.display(relative) ?: continue
            val rowCenterY = center + motion.offset + relative * (motion.step + spread)
            if (ignoreValue != null && number == ignoreValue) {
                clipRect(0f, center - band, size.width, center + band, clipOp = ClipOp.Difference) {
                    drawIgnoreBars(
                        centerX = left + visual / 2f,
                        centerY = rowCenterY,
                        scale = ignoreScale,
                        color = normalColor,
                    )
                }
                clipRect(0f, center - band, size.width, center + band, clipOp = ClipOp.Intersect) {
                    drawIgnoreBars(
                        centerX = left + visual / 2f,
                        centerY = rowCenterY,
                        scale = 1f,
                        color = focusColor,
                    )
                }
            } else {
                val text = formatter(number)
                val normalLayout = textMeasurer.measure(
                    text = text,
                    style = normalStyle,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
                val focusLayout = textMeasurer.measure(
                    text = text,
                    style = focusStyle,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
                val wide = normalLayout.size.width >= size.width
                val normalX = if (wide) 0f else left + (visual - normalLayout.size.width) / 2f
                val focusX = if (wide || focusLayout.size.width >= size.width) 0f else left + (visual - focusLayout.size.width) / 2f
                val normalY = rowCenterY - normalLayout.size.height / 2f
                val focusY = rowCenterY - focusLayout.size.height / 2f

                clipRect(0f, center - band, size.width, center + band, clipOp = ClipOp.Difference) {
                    drawText(
                        textLayoutResult = normalLayout,
                        color = normalColor,
                        topLeft = Offset(normalX, normalY),
                    )
                }
                clipRect(0f, center - band, size.width, center + band, clipOp = ClipOp.Intersect) {
                    drawText(
                        textLayoutResult = focusLayout,
                        color = focusColor,
                        topLeft = Offset(focusX, focusY),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawIgnoreBars(
    centerX: Float,
    centerY: Float,
    scale: Float,
    color: Color,
) {
    val barWidth = NumberPickerDefaults.IgnoreBarWidth.toPx() * scale
    val barHeight = NumberPickerDefaults.IgnoreBarHeight.toPx() * scale
    val gap = NumberPickerDefaults.IgnoreBarSpacing.toPx() * scale
    val totalWidth = barWidth * 2f + gap
    val startX = centerX - totalWidth / 2f
    val topY = centerY - barHeight / 2f
    drawRect(color, Offset(startX, topY), Size(barWidth, barHeight))
    drawRect(color, Offset(startX + barWidth + gap, topY), Size(barWidth, barHeight))
}
