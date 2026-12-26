// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.layout

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.suqi8.coui.kmp.anim.folmeSpring
import io.github.suqi8.coui.kmp.basic.AppBarBlurOverlayDefaults
import io.github.suqi8.coui.kmp.basic.CapsuleOutlineShape
import io.github.suqi8.coui.kmp.basic.GradientStrokeStyle
import io.github.suqi8.coui.kmp.basic.InnerShadowStyle
import io.github.suqi8.coui.kmp.basic.LocalButtonHostColor
import io.github.suqi8.coui.kmp.basic.MaterialShadowEdgeDefaults
import io.github.suqi8.coui.kmp.basic.MaterialStrokeParams
import io.github.suqi8.coui.kmp.basic.PopupBarrierBoundary
import io.github.suqi8.coui.kmp.basic.SpotLightDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.capsuleRimCornerWeight
import io.github.suqi8.coui.kmp.basic.couiGlassSurface
import io.github.suqi8.coui.kmp.basic.couiTouchMotion
import io.github.suqi8.coui.kmp.basic.materialShadowEdge
import io.github.suqi8.coui.kmp.basic.materialShadowEdgeBySize
import io.github.suqi8.coui.kmp.basic.rememberCOUITouchMotionState
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurBlendMode
import io.github.suqi8.coui.kmp.blur.BlurDefaults
import io.github.suqi8.coui.kmp.blur.InternalCouiBlurApi
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayeredBackdrop
import io.github.suqi8.coui.kmp.blur.unwrapLayerBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.LocalCouiBackdrop
import io.github.suqi8.coui.kmp.kit.topappbar.LocalCouiToolbarBackdrop
import io.github.suqi8.coui.kmp.kit.topappbar.LocalCouiToolbarSampleBlurRadius
import io.github.suqi8.coui.kmp.overlay.LocalOverlayPopupBackdrop
import io.github.suqi8.coui.kmp.shader.RuntimeShader
import io.github.suqi8.coui.kmp.shader.asBrush
import io.github.suqi8.coui.kmp.shader.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.squircle.SquircleDefaults
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.squircle.isSquircleEnabled
import io.github.suqi8.coui.kmp.squircle.squircleSurface
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalContentColor
import io.github.suqi8.coui.kmp.theme.LocalDismissState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs

/**
 * Internal shared layout logic for `OverlayBottomSheet` and `WindowBottomSheet`.
 *
 * @param show Whether the bottom sheet is currently shown.
 * @param backgroundColor The background color of the bottom sheet.
 * @param cornerRadius The corner radius of the top corners of the bottom sheet.
 * @param sheetMaxWidth Additional maximum-width cap applied on top of the COUI responsive
 *   grid width (full width on compact windows, a 6-column grid span on medium/expanded ones).
 * @param outsideMargin The margin outside the bottom sheet.
 * @param insideMargin The margin inside the bottom sheet.
 * @param dragHandleColor The color of the drag handle.
 * @param popupHost A composable that provides the container (e.g., DialogLayout or Dialog).
 *   It receives the visibility state and the inner content composable.
 * @param modifier The modifier to be applied to the bottom sheet content.
 * @param title Optional title centered in the top toolbar of the bottom sheet.
 * @param subtitle Optional subtitle centered below [title] in the top toolbar.
 * @param startAction Optional [Composable] to display on the start side of the toolbar.
 * @param endAction Optional [Composable] to display on the end side of the toolbar.
 * @param enableWindowDim Whether to dim the window behind the bottom sheet.
 * @param showDragHandle Whether to draw the drag handle bar at the top of the sheet. ColorOS 17
 *   panels hide it by default (`false`), keeping a slim transparent strip so the panel stays
 *   draggable while toolbar actions sit 15–16dp below the top edge.
 * @param onDismissRequest The callback when the user tries to dismiss the bottom sheet.
 * @param onDismissFinished Invoked when the hide animation completes; not invoked if the hide
 *   is cancelled mid-flight (e.g., by [show] toggling back to true).
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding.
 * @param showInMaxHeight Whether the panel takes the maximum height instead of wrapping its content.
 * @param allowDismiss Whether to allow dismissing the sheet via drag or back gesture.
 * @param dismissOnClickOutside Whether tapping outside the panel dismisses it while [allowDismiss] is true.
 * @param draggable Whether the panel follows drag gestures.
 * @param enablePullUp Whether the panel can be pulled above its resting position with resistance.
 * @param enableNestedScroll Whether to enable nested scrolling for the content.
 * @param topScrollBlur Whether scrolled content fades to transparent along the top of the content
 *   viewport. Nothing is blurred or tinted: as on ColorOS 17, the body is clipped below the header.
 * @param topInset Optional top inset override. If null, calculated from window insets.
 * @param panelPaddingBottom Extra padding the panel adds under its content on top of
 *   [insideMargin.height]. None by default, as on ColorOS 17, where the platform's 60dp foot sits
 *   below the screen edge. It is dropped while the IME is up, where it would only read as dead
 *   space above the keyboard.
 * @param dismissOffsetFraction How far the panel has to be dragged down, as a fraction of its own
 *   height, before releasing it dismisses the sheet. See [BottomSheetDefaults.DismissOffsetFraction].
 * @param content The content of the bottom sheet.
 */
@OptIn(InternalCouiBlurApi::class)
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
internal fun BottomSheetContentLayout(
    show: Boolean,
    backgroundColor: Color,
    cornerRadius: Dp,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    insideMargin: DpSize,
    dragHandleColor: Color,
    popupHost: @Composable (visible: Boolean, content: @Composable () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    enableWindowDim: Boolean = true,
    showDragHandle: Boolean = false,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    defaultWindowInsetsPadding: Boolean = true,
    showInMaxHeight: Boolean = false,
    allowDismiss: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    draggable: Boolean = true,
    enablePullUp: Boolean = true,
    enableNestedScroll: Boolean = true,
    topScrollBlur: Boolean = true,
    topInset: Dp? = null,
    panelPaddingBottom: Dp = BottomSheetDefaults.PanelPaddingBottom,
    headerBottomPadding: Dp = BottomSheetDefaults.PanelPaddingBottom,
    dismissOffsetFraction: Float = BottomSheetDefaults.DismissOffsetFraction,
    backdropReady: () -> Boolean = { true },
    windowed: Boolean = false,
    content: @Composable () -> Unit,
) {
    val animationProgress = remember { Animatable(0f) }
    val scrimProgress = remember { Animatable(0f) }
    val dimAlpha = remember { mutableFloatStateOf(1f) }
    val dragOffsetY = remember { Animatable(0f) }
    val contentScrollOffsetPx = remember { mutableFloatStateOf(0f) }
    val currentOnDismissFinished by rememberUpdatedState(onDismissFinished)
    val currentBackdropReady by rememberUpdatedState(backdropReady)
    val internalVisible = remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val sheetHeightPx = remember { mutableIntStateOf(0) }
    val navigationInset = WindowInsets.tappableElement
    val translationForHeight: (Float) -> Float = remember {
        { height -> height * (1f - animationProgress.value) + dragOffsetY.value }
    }
    val observeSheetTranslation: () -> Float = remember(translationForHeight) {
        { translationForHeight(sheetHeightPx.intValue.toFloat()) }
    }

    LaunchedEffect(show) {
        // COUI samples the panel/container heights when the animation starts; mirror that
        // with a one-shot read (no recomposition subscription).
        val containerPx = (windowInfo.containerSize.height - with(density) { (topInset ?: 0.dp).toPx() }).coerceAtLeast(0f)
        val peek = if (windowed && navigationInset.getBottom(density) > 0) 110.dp else PanelPeekHeight
        val peekPx = with(density) { peek.toPx() }
        if (show) {
            if (!internalVisible.value) {
                animationProgress.snapTo(0f)
                scrimProgress.snapTo(0f)
                dragOffsetY.snapTo(0f)
                dimAlpha.floatValue = 1f
                contentScrollOffsetPx.floatValue = 0f
            }
            internalVisible.value = true
            snapshotFlow { sheetHeightPx.intValue }.first { it > 0 }
            if (!currentBackdropReady()) {
                withTimeoutOrNull(80L) {
                    snapshotFlow { currentBackdropReady() }.first { it }
                }
            }
        } else if (!internalVisible.value) {
            return@LaunchedEffect
        }

        val travelPx = sheetHeightPx.intValue.toFloat().coerceAtLeast(1f)
        if (dragOffsetY.value != 0f) {
            // Change targets from the last drawn position, including a partially completed drag.
            animationProgress.snapTo(animationProgress.value - dragOffsetY.value / travelPx)
            dragOffsetY.snapTo(0f)
        }
        scrimProgress.snapTo(scrimProgress.value * dimAlpha.floatValue)
        dimAlpha.floatValue = 1f

        val target = if (show) 1f else 0f
        val slide = couiPanelSlideSpring(show, travelPx, containerPx, peekPx)
        coroutineScope {
            launch { scrimProgress.animateTo(target, slide) }
            animationProgress.animateTo(target, slide)
        }
        if (!show) {
            internalVisible.value = false
            sheetHeightPx.intValue = 0
            currentOnDismissFinished?.invoke()
        }
    }

    if (!show && !internalVisible.value) return

    val coroutineScope = rememberCoroutineScope()
    val dragSnapChannel = remember { Channel<Float>(capacity = Channel.CONFLATED) }
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)

    val requestDismiss: () -> Unit = remember {
        { currentOnDismissRequest?.invoke() }
    }

    val resetGesture: suspend () -> Unit = {
        coroutineScope {
            val restore = tween<Float>(durationMillis = 150)
            launch { dragOffsetY.animateTo(0f, animationSpec = restore) }
            animate(dimAlpha.floatValue, 1f, animationSpec = restore) { value, _ -> dimAlpha.floatValue = value }
        }
    }

    LaunchedEffect(dragOffsetY) {
        for (target in dragSnapChannel) dragOffsetY.snapTo(target)
    }

    popupHost(internalVisible.value) {
        val entered by remember { derivedStateOf { animationProgress.value == 1f && !animationProgress.isRunning } }
        val dark = COUITheme.colorScheme.background.luminance() < 0.5f
        val hostBackdrop = LocalBackdrop.current
        val windowGlass = if (windowed && hostBackdrop != null && isRuntimeShaderSupported() && isBlurEnabled()) {
            rememberWindowSheetGlass(observeSheetTranslation)
        } else {
            null
        }
        val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        NavigationBackHandler(
            state = navigationEventState,
            isBackEnabled = show,
            onBackCancelled = { coroutineScope.launch { resetGesture() } },
            onBackCompleted = {
                if (allowDismiss) {
                    if (!entered || dragOffsetY.value == 0f) {
                        requestDismiss()
                    } else {
                        coroutineScope.launch {
                            animateDismissOffScreen(
                                dragOffsetY = dragOffsetY,
                                sheetHeightPx = sheetHeightPx.intValue,
                                windowHeightPx = windowInfo.containerSize.height.toFloat(),
                                dimAlpha = dimAlpha,
                                onDismiss = requestDismiss,
                            )
                        }
                    }
                } else {
                    coroutineScope.launch { resetGesture() }
                }
            },
        )

        LaunchedEffect(show, entered, allowDismiss) {
            if (!show || !entered) return@LaunchedEffect
            // Collect inside a single coroutine so the per-frame `transitionState` ticks during a
            // back gesture do not cancel/relaunch the LaunchedEffect on every progress update.
            snapshotFlow { navigationEventState.transitionState }
                .collect { transitionState ->
                    if (
                        transitionState is NavigationEventTransitionState.InProgress &&
                        transitionState.direction == NavigationEventTransitionState.TRANSITIONING_BACK
                    ) {
                        val maxOffset = if (sheetHeightPx.intValue > 0) sheetHeightPx.intValue.toFloat() else 500f
                        val offset = transitionState.latestEvent.progress * maxOffset
                        val finalOffset = if (!allowDismiss) offset * 0.1f else offset
                        dragSnapChannel.trySend(finalOffset)
                        if (allowDismiss) dimAlpha.floatValue = 1f - transitionState.latestEvent.progress
                    }
                }
        }

        val blurEnabled = isBlurEnabled()
        val effectiveOuterBackdrop = LocalOverlayPopupBackdrop.current ?: LocalBackdrop.current
        // Record the full sheet overlay (dim scrim + frosted sheet surface + white cards/rows) so
        // any OverlayListPopup opened inside the sheet blurs the sheet's own rendered content
        // instead of sampling straight through to the host window beneath it. Zero cost when idle.
        val sheetOverlayLayer = if (blurEnabled) {
            val upstreamLayer = effectiveOuterBackdrop?.unwrapLayerBackdrop()
            if (upstreamLayer != null) {
                rememberLayerBackdrop(upstream = upstreamLayer)
            } else {
                rememberLayerBackdrop()
            }
        } else {
            null
        }
        val sheetPopupBackdrop: Backdrop? = when {
            !blurEnabled || sheetOverlayLayer == null -> null

            effectiveOuterBackdrop != null -> rememberLayeredBackdrop(
                parent = effectiveOuterBackdrop,
                overlay = sheetOverlayLayer,
            )

            else -> sheetOverlayLayer
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (sheetOverlayLayer != null) Modifier.layerBackdrop(sheetOverlayLayer) else Modifier),
        ) {
            CompositionLocalProvider(
                LocalBackdrop provides effectiveOuterBackdrop,
                LocalWindowSheetGlass provides windowGlass,
            ) {
                if (enableWindowDim) {
                    val baseColor = if (windowed) {
                        Color.Black.copy(alpha = if (dark) 0.6f else 0.2f)
                    } else {
                        COUITheme.colorScheme.windowDimming
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val alpha = (dimAlpha.floatValue * scrimProgress.value).coerceIn(0f, 1f)
                                drawRect(baseColor.copy(alpha = baseColor.alpha * alpha))
                            },
                    )
                }

                val outsideDismissible = entered && allowDismiss && dismissOnClickOutside
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        // Key on the flags so the gesture coroutine restarts with the latest closure
                        // when the consumer toggles them; otherwise the in-flight detector keeps the stale value.
                        .then(
                            if (!show) {
                                Modifier
                            } else {
                                Modifier
                                    .pointerInput(outsideDismissible) {
                                        detectTapGestures(
                                            onTap = {
                                                if (outsideDismissible) {
                                                    requestDismiss()
                                                }
                                            },
                                        )
                                    }
                                    .semantics {
                                        if (outsideDismissible) {
                                            onClick(label = "Dismiss") {
                                                requestDismiss()
                                                true
                                            }
                                        }
                                    }
                            },
                        ),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    if (windowGlass != null && hostBackdrop != null) {
                        WindowSheetGlassSource(
                            windowGlass,
                            hostBackdrop,
                            dark = dark,
                            modifier = Modifier.matchParentSize(),
                        )
                    }
                    val sheetModifier = modifier.graphicsLayer {
                        translationY = translationForHeight(size.height)
                    }

                    BottomSheetContent(
                        title = title,
                        subtitle = subtitle,
                        backgroundColor = backgroundColor,
                        cornerRadius = cornerRadius,
                        sheetMaxWidth = sheetMaxWidth,
                        outsideMargin = outsideMargin,
                        insideMargin = insideMargin,
                        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                        dragHandleColor = dragHandleColor,
                        showDragHandle = showDragHandle,
                        showInMaxHeight = showInMaxHeight,
                        allowDismiss = allowDismiss,
                        draggable = draggable,
                        enablePullUp = enablePullUp,
                        topScrollBlur = topScrollBlur,
                        sheetHeightPx = sheetHeightPx,
                        dragOffsetY = dragOffsetY,
                        contentScrollOffsetPx = contentScrollOffsetPx,
                        dimAlpha = dimAlpha,
                        dragSnapChannel = dragSnapChannel,
                        onDismissRequest = {
                            if (allowDismiss) {
                                requestDismiss()
                            }
                        },
                        modifier = sheetModifier,
                        topInset = topInset,
                        panelPaddingBottom = panelPaddingBottom,
                        headerBottomPadding = headerBottomPadding,
                        dismissOffsetFraction = dismissOffsetFraction,
                        enableNestedScroll = enableNestedScroll,
                        allowTouches = show && entered,
                        startAction = startAction?.let { action ->
                            {
                                CompositionLocalProvider(
                                    LocalDismissState provides requestDismiss,
                                    LocalOverlayPopupBackdrop provides sheetPopupBackdrop,
                                ) { action() }
                            }
                        },
                        endAction = endAction?.let { action ->
                            {
                                CompositionLocalProvider(
                                    LocalDismissState provides requestDismiss,
                                    LocalOverlayPopupBackdrop provides sheetPopupBackdrop,
                                ) { action() }
                            }
                        },
                        content = {
                            CompositionLocalProvider(
                                LocalDismissState provides requestDismiss,
                                LocalOverlayPopupBackdrop provides sheetPopupBackdrop,
                            ) {
                                PopupBarrierBoundary(content)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
internal fun BottomSheetContent(
    title: String?,
    backgroundColor: Color,
    cornerRadius: Dp,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    insideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    dragHandleColor: Color,
    allowDismiss: Boolean,
    sheetHeightPx: MutableIntState,
    dragOffsetY: Animatable<Float, *>,
    dimAlpha: MutableFloatState,
    dragSnapChannel: Channel<Float>,
    onDismissRequest: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showDragHandle: Boolean = false,
    showInMaxHeight: Boolean = false,
    draggable: Boolean = true,
    enablePullUp: Boolean = true,
    topScrollBlur: Boolean = true,
    contentScrollOffsetPx: MutableFloatState = remember { mutableFloatStateOf(0f) },
    topInset: Dp? = null,
    panelPaddingBottom: Dp = BottomSheetDefaults.PanelPaddingBottom,
    headerBottomPadding: Dp = BottomSheetDefaults.PanelPaddingBottom,
    enableNestedScroll: Boolean = true,
    dismissOffsetFraction: Float = BottomSheetDefaults.DismissOffsetFraction,
    allowTouches: Boolean = true,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val windowInfo = LocalWindowInfo.current
    // `containerDpSize` converts at the platform density, so under a `LocalDensity` override (a
    // ColorOS app pinned to its system density, say) it disagrees with every other dp here and the
    // height cap lets the sheet run up under the status bar. Convert the pixels with ours instead.
    val windowHeight = with(density) { windowInfo.containerSize.height.toDp() }
    // Do NOT use windowHeight as a remember key — IME resize would recreate handlers and trigger dismiss.
    val currentWindowHeight by rememberUpdatedState(windowHeight)
    val coroutineScope = rememberCoroutineScope()

    val settlingJob = remember { mutableStateOf<Job?>(null) }
    val isSettling = remember { mutableStateOf(false) }
    val calculatedTopInset = if (topInset != null) {
        topInset
    } else {
        val statusBars = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val captionBar = WindowInsets.captionBar.asPaddingValues().calculateTopPadding()
        val displayCutout = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
        maxOf(statusBars, captionBar, displayCutout)
    }

    val calculateNewOffset = remember(allowDismiss, enablePullUp, sheetHeightPx, currentWindowHeight, density) {
        { current: Float, delta: Float ->
            val upLimitPx = if (enablePullUp) {
                pullUpLimitPx(
                    windowHeightPx = with(density) { currentWindowHeight.toPx() },
                    sheetHeightPx = sheetHeightPx.intValue.toFloat(),
                    density = density,
                )
            } else {
                0f
            }
            val newOffset = current + delta
            if (newOffset < 0) {
                // COUIBottomSheetDialog's pull-up listener drags the parent padding by 0.2 of the
                // pull, clamped to `coui_panel_pull_up_max_offset` and to the panel top.
                (current + delta * PULL_UP_FRICTION).coerceIn(-upLimitPx, 0f)
            } else if (newOffset >= 0 && !allowDismiss) {
                val dampingFactor = 0.1f
                val dampedAmount = if (delta > 0) delta * dampingFactor else delta
                (current + dampedAmount).coerceAtLeast(0f)
            } else {
                newOffset
            }
        }
    }

    val visibleSheetHeightPx: () -> Float = {
        val total = sheetHeightPx.intValue.toFloat()
        val imePx = imeInsets.getBottom(density).toFloat()
        (total - imePx).coerceAtLeast(1f)
    }

    // COUIBottomSheetBehavior.calculatePanelOutsideAlpha: 1 - (top - expandedOffset) / parentHeight.
    // The divisor is the parent (window) height, not the panel's, so a short panel dragged to the
    // bottom edge still leaves most of the scrim; the rest fades out with the dismiss animation.
    val updateDimAlpha = remember(allowDismiss, density, currentWindowHeight) {
        { offset: Float ->
            val thresholdPx = with(density) { currentWindowHeight.toPx() }.takeIf { it > 0f } ?: 500f
            val alpha = if (offset >= 0 && allowDismiss) {
                1f - (offset / thresholdPx).coerceIn(0f, 1f)
            } else {
                1f
            }
            dimAlpha.floatValue = alpha
        }
    }

    // Settlement logic
    val performSettle: (Float) -> Unit = remember(allowDismiss, density, dismissOffsetFraction) {
        { velocity ->
            settlingJob.value?.cancel()
            isSettling.value = true
            settlingJob.value = coroutineScope.launch {
                val currentOffset = dragOffsetY.value
                val windowHeightPx = with(density) { currentWindowHeight.toPx() }
                val visiblePx = visibleSheetHeightPx()
                // COUIBottomSheetDialog skips the collapsed state (skipCollapsed = true), so
                // COUIBottomSheetBehavior's drag callback hides the panel when it is released
                // below the midpoint of its visible height (`releasedLow`: top > (parentHeight +
                // expandedOffset) / 2) or flung down faster than 500 px/s (with |vx| < |vy|).
                // There is no release projection.
                val shouldDismiss = allowDismiss && sheetHeightPx.intValue > 0 && currentOffset > 0f &&
                    velocity >= 0f && (currentOffset >= visiblePx * dismissOffsetFraction || velocity > SIGNIFICANT_VELOCITY_PX)

                try {
                    if (shouldDismiss) {
                        if (currentOffset >= windowHeightPx) {
                            onDismissRequest?.invoke()
                        } else {
                            animateDismissOffScreen(
                                dragOffsetY = dragOffsetY,
                                sheetHeightPx = sheetHeightPx.intValue,
                                windowHeightPx = windowHeightPx,
                                dimAlpha = dimAlpha,
                                velocity = velocity,
                            ) {
                                onDismissRequest?.invoke()
                            }
                        }
                    } else {
                        val effectiveVelocity = if (!allowDismiss && velocity > 0) 0f else velocity
                        dragOffsetY.animateTo(
                            targetValue = 0f,
                            // Back from a pull-up: COUIBottomSheetDialog.doSpringBackReboundAnim, a
                            // Rebound spring from bounciness 6 / speed 42 (k ≈ 979, ζ ≈ 0.69, a small
                            // overshoot). Back from a downward drag: the behavior's settle spring,
                            // response 0.4 with no bounce.
                            animationSpec = if (currentOffset < 0f) {
                                spring(dampingRatio = PULL_UP_REBOUND_DAMPING, stiffness = PULL_UP_REBOUND_STIFFNESS)
                            } else {
                                folmeSpring(damping = 1f, response = 0.4f)
                            },
                            initialVelocity = effectiveVelocity,
                        ) {
                            updateDimAlpha(value)
                        }
                        dimAlpha.floatValue = 1f
                    }
                } catch (_: CancellationException) {
                    // Animation is interrupted
                } finally {
                    // Reset state after animation completes
                    isSettling.value = false
                }
            }
        }
    }

    // Nested scroll logic: always observes child scroll consumption to drive the top scroll blur
    // and fading edge, and forwards drag-to-dismiss gestures when `enableNestedScroll && draggable`.
    val nestedScrollConnection = remember(enableNestedScroll, draggable, allowDismiss, dismissOffsetFraction, density) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enableNestedScroll || !draggable) return Offset.Zero

                // Allow interruption whenever settling
                if (isSettling.value) {
                    settlingJob.value?.cancel()
                    isSettling.value = false
                }

                val delta = available.y
                // If the sheet is offset, prioritize restoring its position
                if (delta < 0 && dragOffsetY.value > 0) {
                    val newOffset = calculateNewOffset(dragOffsetY.value, delta).coerceAtLeast(0f)
                    val consumedY = dragOffsetY.value - newOffset
                    if (consumedY != 0f) {
                        dragSnapChannel.trySend(newOffset)
                        updateDimAlpha(newOffset)
                        return Offset(0f, consumedY * -1f)
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                // Track scrolled content displacement so the top progressive blur and fade ramp in
                // smoothly once the child leaves rest and clear cleanly back to 0 at the top edge.
                if (consumed.y != 0f) {
                    contentScrollOffsetPx.floatValue = (contentScrollOffsetPx.floatValue - consumed.y).coerceAtLeast(0f)
                }
                if (available.y > 0f && consumed.y >= 0f) {
                    contentScrollOffsetPx.floatValue = 0f
                }

                if (!enableNestedScroll || !draggable) return Offset.Zero

                val delta = available.y
                if (delta > 0) {
                    if (!allowDismiss) return Offset.Zero

                    if (isSettling.value) {
                        settlingJob.value?.cancel()
                        isSettling.value = false
                    }

                    val newOffset = calculateNewOffset(dragOffsetY.value, delta)
                    dragSnapChannel.trySend(newOffset)
                    updateDimAlpha(newOffset)

                    // Dismiss immediately if dragged beyond window height
                    val windowHeightPx = with(density) { currentWindowHeight.toPx() }
                    if (newOffset > windowHeightPx) {
                        performSettle(0f)
                        return available
                    }

                    return available
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!enableNestedScroll || !draggable || isSettling.value) return Velocity.Zero

                // Take over fling if the sheet is offset
                if (dragOffsetY.value > 0) {
                    performSettle(available.y)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!enableNestedScroll || !draggable || isSettling.value) return Velocity.Zero

                if (dragOffsetY.value > 0) {
                    performSettle(available.y)
                    return available
                }
                return super.onPostFling(consumed, available)
            }
        }
    }

    BottomSheetColumn(
        title = title,
        subtitle = subtitle,
        startAction = startAction,
        endAction = endAction,
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        dragHandleColor = dragHandleColor,
        showDragHandle = showDragHandle,
        showInMaxHeight = showInMaxHeight,
        allowDismiss = allowDismiss,
        draggable = draggable,
        enablePullUp = enablePullUp,
        topScrollBlur = topScrollBlur,
        windowHeight = windowHeight,
        topInset = calculatedTopInset,
        panelPaddingBottom = panelPaddingBottom,
        headerBottomPadding = headerBottomPadding,
        sheetHeightPx = sheetHeightPx,
        dragOffsetY = dragOffsetY,
        contentScrollOffsetPx = contentScrollOffsetPx,
        nestedScrollConnection = nestedScrollConnection,
        coroutineScope = coroutineScope,
        dragSnapChannel = dragSnapChannel,
        onSettle = performSettle,
        onUpdateAlpha = updateDimAlpha,
        modifier = modifier,
        allowTouches = allowTouches,
        content = content,
    )
}

@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
private fun BottomSheetColumn(
    title: String?,
    subtitle: String?,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
    backgroundColor: Color,
    cornerRadius: Dp,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    insideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    dragHandleColor: Color,
    showDragHandle: Boolean,
    showInMaxHeight: Boolean,
    allowDismiss: Boolean,
    draggable: Boolean,
    enablePullUp: Boolean,
    topScrollBlur: Boolean,
    windowHeight: Dp,
    topInset: Dp,
    panelPaddingBottom: Dp,
    headerBottomPadding: Dp,
    sheetHeightPx: MutableIntState,
    dragOffsetY: Animatable<Float, *>,
    contentScrollOffsetPx: MutableFloatState,
    nestedScrollConnection: NestedScrollConnection,
    coroutineScope: CoroutineScope,
    dragSnapChannel: Channel<Float>,
    onSettle: (velocity: Float) -> Unit,
    onUpdateAlpha: (Float) -> Unit,
    modifier: Modifier = Modifier,
    allowTouches: Boolean = true,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    // COUI grid width plus `sheetMaxWidth` as an additional caller-supplied cap.
    val windowSize = LocalWindowInfo.current.containerDpSize
    val effectiveMaxWidth = remember(windowSize, sheetMaxWidth) {
        min(sheetMaxWidth, couiPanelMaxWidth(windowSize))
    }
    // A panel full of content stops a little below the status bar instead of butting against it,
    // so its rounded top edge and toolbar read as a sheet over the page, not part of the bar.
    val maxSheetHeight = (windowHeight - topInset - BottomSheetDefaults.MaxHeightTopGap).coerceAtLeast(0.dp)
    // ColorOS 17 frosts every panel: `COUIBottomSheetDialog.initBlurParams()` feeds
    // `COUIBackgroundBlurBuilder` the two-tone recipe `coui_bottomdialog_list_mix_blur_*` +
    // `coui_bottomdialog_list_blend_blur_*` at `coui_bottomdialog_blur_radius`, and
    // `updateBlurAlphaParams()` scales the mix alpha with the reveal progress. Below Android 13 —
    // or with no backdrop — the surface falls back to the flat `squircleSurface` fill.
    val panelShape = SquircleShape(
        topStart = cornerRadius,
        topEnd = cornerRadius,
        bottomEnd = 0.dp,
        bottomStart = 0.dp,
        squircleEnabled = isSquircleEnabled(),
        weight = BottomSheetDefaults.CornerWeight,
    )
    val outerBackdrop = LocalBackdrop.current
    val glass = LocalWindowSheetGlass.current
    val panelSurface = if (glass != null) {
        with(glass) { Modifier.clip(panelShape).sample(backgroundColor) }
    } else Modifier.couiGlassSurface(
        backdrop = outerBackdrop,
        shape = panelShape,
        containerColor = backgroundColor,
        fallback = Modifier.squircleSurface(
            color = backgroundColor,
            topStart = cornerRadius,
            topEnd = cornerRadius,
            bottomEnd = 0.dp,
            bottomStart = 0.dp,
            weight = BottomSheetDefaults.CornerWeight,
        ),
        blurRadius = BottomSheetDefaults.blurRadius(),
        blendColors = BottomSheetDefaults.blurColors(),
    )
    // Capture the panel's pure surface background (before toolbar/body children) so sheet header
    // HighlightedIconButtons use the same TopAppBarButton glass pipeline and feedback as TopAppBar.
    val sheetSurfaceBackdrop = if (isBlurEnabled()) {
        rememberLayerBackdrop(backgroundColor = backgroundColor)
    } else {
        null
    }
    val sheetCouiBackdrop = remember(sheetSurfaceBackdrop, density) {
        sheetSurfaceBackdrop?.let { CouiBackdrop(it, density) }
    }
    sheetCouiBackdrop?.RetainWhileComposed()
    val topScrollAlpha: () -> Float = remember(density, contentScrollOffsetPx) {
        { AppBarBlurOverlayDefaults.scrollAlpha(contentScrollOffsetPx.floatValue, density) }
    }
    val pullUpLimitPxProvider: () -> Float = remember(enablePullUp, windowHeight, sheetHeightPx, density) {
        {
            if (enablePullUp) {
                pullUpLimitPx(
                    windowHeightPx = with(density) { windowHeight.toPx() },
                    sheetHeightPx = sheetHeightPx.intValue.toFloat(),
                    density = density,
                )
            } else {
                0f
            }
        }
    }
    val handlePressAlpha = remember { Animatable(0f) }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        OverscrollBackground(
            dragOffsetY = dragOffsetY,
            sheetMaxWidth = effectiveMaxWidth,
            outsideMargin = outsideMargin,
            backgroundColor = backgroundColor,
        )

        Box(
            modifier = modifier
                .then(
                    if (allowTouches) {
                        Modifier.pointerInput(Unit) { detectTapGestures { /* Consume click */ } }
                    } else {
                        Modifier
                    },
                )
                // COUIBottomSheetBehavior defaults `mGlobalDrag = true`: any non-scrolling area of
                // the panel (the toolbar, a close capsule dragged vertically past slop, or a short
                // body with no scroll container) drags the sheet, while child scrollables still claim
                // vertical scroll first and hand overscroll to `nestedScrollConnection`.
                .then(
                    if (draggable && allowTouches) {
                        Modifier.draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { dragAmount ->
                                val newOffset = dragOffsetY.value + dragAmount
                                val finalOffset = if (newOffset < 0) {
                                    (dragOffsetY.value + dragAmount * PULL_UP_FRICTION).coerceIn(-pullUpLimitPxProvider(), 0f)
                                } else if (newOffset >= 0 && !allowDismiss) {
                                    val dampedAmount = if (dragAmount > 0) dragAmount * 0.1f else dragAmount
                                    (dragOffsetY.value + dampedAmount).coerceAtLeast(0f)
                                } else {
                                    newOffset
                                }
                                dragSnapChannel.trySend(finalOffset)
                                onUpdateAlpha(finalOffset)
                            },
                            onDragStarted = {
                                if (showDragHandle) coroutineScope.animateHandlePressDown(handlePressAlpha)
                            },
                            onDragStopped = { velocity ->
                                if (showDragHandle) coroutineScope.animateHandlePressRelease(handlePressAlpha)
                                onSettle(velocity)
                            },
                        )
                    } else {
                        Modifier
                    },
                )
                .nestedScroll(nestedScrollConnection)
                .widthIn(max = effectiveMaxWidth)
                .fillMaxWidth()
                .then(
                    if (showInMaxHeight) {
                        Modifier.height(maxSheetHeight)
                    } else {
                        Modifier
                            .wrapContentHeight()
                            .heightIn(max = maxSheetHeight)
                    },
                )
                .onGloballyPositioned { coordinates ->
                    // Capture the full rendered sheet surface height (including any inner IME
                    // padding) so enter/exit translations slide the entire panel off-screen.
                    sheetHeightPx.intValue = coordinates.size.height
                }
                .padding(horizontal = outsideMargin.width),
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(panelSurface)
                    .then(
                        if (sheetSurfaceBackdrop != null) {
                            Modifier.layerBackdrop(sheetSurfaceBackdrop)
                        } else {
                            Modifier
                        },
                    )
                    .then(
                        if (isBlurEnabled()) {
                            Modifier.materialShadowEdge(
                                stroke = BottomSheetDefaults.stroke(),
                                cornerWeight = BottomSheetDefaults.CornerWeight,
                                cornerRadius = cornerRadius,
                                edgeStyle = GradientStrokeStyle.EDGE_STYLE_2,
                                shadowStyle = InnerShadowStyle.SHADOW_STYLE_2,
                            )
                        } else {
                            Modifier
                        },
                    ),
            )

            val bottomPaddingModifier = if (defaultWindowInsetsPadding) {
                bottomSheetFootPaddingModifier(
                    insideMarginBottom = insideMargin.height,
                    panelPaddingBottom = panelPaddingBottom,
                )
            } else {
                Modifier.padding(bottom = insideMargin.height + panelPaddingBottom)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // Keep the sheet surface anchored to the window bottom behind the IME and lift
                    // only the inner content, avoiding a seam between the sheet edge and a rounded IME.
                    .then(if (defaultWindowInsetsPadding) Modifier.imePadding() else Modifier)
                    .padding(horizontal = insideMargin.width)
                    .then(bottomPaddingModifier),
            ) {
                val panelHostColor = if (outerBackdrop != null && isBlurEnabled()) {
                    Color(0xFFF0F0F0)
                } else {
                    backgroundColor
                }
                CompositionLocalProvider(
                    LocalBackdrop provides (sheetSurfaceBackdrop ?: outerBackdrop),
                    LocalCouiBackdrop provides (sheetCouiBackdrop ?: LocalCouiBackdrop.current),
                    LocalCouiToolbarBackdrop provides (sheetCouiBackdrop ?: LocalCouiToolbarBackdrop.current),
                    LocalCouiToolbarSampleBlurRadius provides 0f,
                    LocalButtonHostColor provides panelHostColor,
                ) {
                    DragHandleArea(
                        dragHandleColor = dragHandleColor,
                        showDragHandle = showDragHandle,
                        draggable = draggable,
                        pressAlpha = handlePressAlpha,
                        coroutineScope = coroutineScope,
                        headerBottomPadding = headerBottomPadding,
                    ) {
                        if (title != null || subtitle != null || startAction != null || endAction != null) {
                            TitleAndActionsRow(
                                title = title,
                                subtitle = subtitle,
                                startAction = startAction,
                                endAction = endAction,
                            )
                        }
                    }

                    BottomSheetScrollableBody(
                        topScrollBlur = topScrollBlur,
                        scrollFraction = topScrollAlpha,
                        modifier = if (showInMaxHeight) {
                            Modifier.weight(1f).fillMaxWidth()
                        } else {
                            Modifier.weight(1f, fill = false).fillMaxWidth()
                        },
                        content = content,
                    )
                }
            }
        }
    }
}

/**
 * Wraps the sheet's body with an optional transparent fading edge that ramps in as scrollable
 * content moves past the top of the viewport.
 *
 * The caller's [content] is stacked in a [Column], exactly as it was laid out directly inside the
 * sheet column before this wrapper existed, so a multi-child body never piles up at `(0, 0)`.
 *
 * ColorOS 17 never blurs or tints scrolled-under panel content: `coui_panel_layout` stacks the
 * `bottom_sheet_toolbar` (`background="@null"`) above `panel_container` in a plain vertical
 * `LinearLayout`, `COUIPanelFragment` only toggles the toolbar's button material
 * (`setIsDrawableMaterialEffect`), and the only blur `COUIBottomSheetDialog` owns is the panel's own
 * background (`COUIBackgroundBlurBuilder`). The header is therefore not floating, so the top of the
 * body viewport is always *visible content*: a blurred copy of that content (the former progressive
 * band) smeared the first child (a title, a card's lit rim) into a bright grey bar instead of
 * hiding anything. The body simply scrolls out at the header's bottom edge as on the device, and
 * [topScrollBlur] only adds a transparent fading edge of [BottomSheetDefaults.TopScrollFadeHeight]:
 * it never paints a colour of its own and lets the panel's material show through, so it reads the
 * same over a light or a dark panel.
 *
 * @param topScrollBlur Whether the scrolled content fades out along the top edge.
 * @param scrollFraction The scroll-driven fraction, `0` at rest. At `0` the body is drawn as is.
 */
@Composable
internal fun BottomSheetScrollableBody(
    topScrollBlur: Boolean,
    scrollFraction: () -> Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.clipToBounds().then(
            if (topScrollBlur) {
                Modifier.bottomSheetTopFadeEdge(
                    scrollFraction = scrollFraction,
                    fadeLength = BottomSheetDefaults.TopScrollFadeHeight,
                )
            } else {
                Modifier
            },
        ),
    ) {
        content()
    }
}

/**
 * Top vertical fading edge driven by [scrollFraction], matching `DialogScrollFadingEdge`:
 * fades scrolled content smoothly to transparent at the top edge while keeping zero offscreen
 * layer cost at rest (`scrollFraction() <= 0f`).
 */
private fun Modifier.bottomSheetTopFadeEdge(
    scrollFraction: () -> Float,
    fadeLength: Dp,
): Modifier = this
    .graphicsLayer {
        compositingStrategy = if (scrollFraction() > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }
    .drawWithContent {
        drawContent()
        val fraction = scrollFraction().coerceIn(0f, 1f)
        val fadePx = (fadeLength.toPx() * fraction).coerceAtMost(size.height / 2f)
        if (fadePx <= 0f) return@drawWithContent
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black),
                startY = 0f,
                endY = fadePx,
            ),
            size = Size(size.width, fadePx),
            blendMode = BlendMode.DstIn,
        )
    }

/**
 * Renders the elastic background fill that follows the sheet upward when the user
 * drags past the top of its contents (negative `dragOffsetY`). Lives in its own
 * composable so the only state it reads — `dragOffsetY.value` — invalidates this
 * subtree alone, leaving the surrounding [BottomSheetColumn] free of per-frame
 * recomposition during a drag.
 */
@Composable
private fun BoxScope.OverscrollBackground(
    dragOffsetY: Animatable<Float, *>,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    backgroundColor: Color,
) {
    val density = LocalDensity.current
    val overscrollOffsetPx by remember { derivedStateOf { (-dragOffsetY.value).coerceAtLeast(0f) } }
    if (overscrollOffsetPx > 0f) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = sheetMaxWidth)
                .fillMaxWidth()
                .height(with(density) { overscrollOffsetPx.toDp() } + 1.dp)
                .padding(horizontal = outsideMargin.width)
                .then(
                    LocalWindowSheetGlass.current?.let { glass ->
                        with(glass) { Modifier.clipToBounds().sample(backgroundColor, followsSheet = false) }
                    } ?: Modifier.background(backgroundColor),
                ),
        )
    }
}

/**
 * Builds the bottom padding modifier for [BottomSheetPanel] without reading IME insets during
 * composition.
 *
 * When [panelPaddingBottom] is non-positive, IME insets are not subscribed at all. When positive,
 * the visibility check is collapsed through `derivedStateOf` and read lazily inside [PaddingValues]
 * during layout so keyboard animation frames never recompose the sheet panel.
 */
@Composable
internal fun bottomSheetFootPaddingModifier(
    insideMarginBottom: Dp,
    panelPaddingBottom: Dp,
    imeInsetsProvider: @Composable () -> WindowInsets = { WindowInsets.ime },
): Modifier {
    if (panelPaddingBottom <= 0.dp) {
        return Modifier.padding(bottom = insideMarginBottom)
    }
    val density = LocalDensity.current
    val imeInsets = imeInsetsProvider()
    val isImeVisible = remember(imeInsets, density) {
        derivedStateOf { imeInsets.getBottom(density) > 0 }
    }
    val paddingValues = remember(insideMarginBottom, panelPaddingBottom, isImeVisible) {
        object : PaddingValues {
            override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = 0.dp

            override fun calculateTopPadding(): Dp = 0.dp

            override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = 0.dp

            override fun calculateBottomPadding(): Dp = insideMarginBottom +
                if (isImeVisible.value) 0.dp else panelPaddingBottom
        }
    }
    return Modifier.padding(paddingValues)
}

/** Easing curve matching COUIEaseInterpolator (cubic-bezier 0.33, 0, 0.67, 1). */
private val CouiEaseEasing = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)

/**
 * Peek height used to normalize the panel travel fraction.
 * COUI `coui_panel_default_peek_height_in_gesture`.
 */
private val PanelPeekHeight = 82.dp

/** `coui_panel_pull_up_max_offset`: the furthest the panel can be pulled above its top edge. */
private val PanelPullUpMaxOffset = 28.dp

/** `COUIBottomSheetDialog`'s pull-up listener moves the parent padding by 0.2 of the drag. */
private const val PULL_UP_FRICTION = 0.2f

/** Rebound `SpringConfig.fromBouncinessAndSpeed(6, 42)` converted to a mass-1 spring (tension ≈ 979). */
private const val PULL_UP_REBOUND_STIFFNESS = 979f

/** Damping ratio of the same Rebound spring (friction ≈ 43 → ζ ≈ 0.69). */
private const val PULL_UP_REBOUND_DAMPING = 0.69f

/** `COUIBottomSheetBehavior` projects the release velocity 0.1s ahead before comparing. */

/** `COUIBottomSheetBehavior.onViewReleased`'s `f4 > 500.0f` downward-fling threshold, in px/s. */
private const val SIGNIFICANT_VELOCITY_PX = 500f

/**
 * `COUIBottomSheetDialog.getPanelPullUpListener().onDragging` clamps the pull to
 * `min(coui_panel_pull_up_max_offset, panel top)`.
 */
private fun pullUpLimitPx(windowHeightPx: Float, sheetHeightPx: Float, density: Density): Float {
    val panelTopPx = (windowHeightPx - sheetHeightPx).coerceAtLeast(0f)
    return minOf(with(density) { PanelPullUpMaxOffset.toPx() }, panelTopPx)
}

/**
 * Spring spec of the COUI panel slide, `COUIBottomSheetDialog.getTranslationResponse`: damping
 * ratio 1 and a response interpolated by the travel fraction `(travel - peek) / (container - peek)`
 * between 0.25 and 0.45 when showing, between 0.18 and 0.37 when hiding.
 */
private fun couiPanelSlideSpring(
    entering: Boolean,
    travelPx: Float,
    containerPx: Float,
    peekPx: Float,
): SpringSpec<Float> {
    val small = if (entering) 0.25f else 0.18f
    val large = if (entering) 0.45f else 0.37f
    val denominator = containerPx - peekPx
    val fraction = if (denominator > 0f) ((travelPx - peekPx) / denominator).coerceIn(0f, 1f) else 1f
    // COUI-Kit's spring settles at pixel precision. Our spring animates progress, so convert one
    // pixel to progress to keep a tall sheet from skipping the last part of its upward travel.
    return folmeSpring(
        damping = 1f,
        response = small + (large - small) * fraction,
        visibilityThreshold = 1f / travelPx,
    )
}

/**
 * Maximum panel width from the COUI responsive layout grid: full width on compact windows
 * (< 600dp), otherwise a 6-column span of the 8-column (margin 24dp, gutter 8dp) or
 * 12-column (margin 40dp, gutter 12dp) grid, chosen by the COUI window size classes.
 */
private fun couiPanelMaxWidth(windowSize: DpSize): Dp {
    val width = windowSize.width.value
    val height = windowSize.height.value
    if (width < 600f) return Dp.Infinity
    val eightColumns = width < 840f || height < 480f || (height >= 900f && height > width && width < 960f)
    return if (eightColumns) {
        ((width - 2f * 24f - 7f * 8f) / 8f * 6f + 5f * 8f).dp
    } else {
        ((width - 2f * 40f - 11f * 12f) / 12f * 6f + 5f * 12f).dp
    }
}

private fun CoroutineScope.animateHandlePressDown(pressAlpha: Animatable<Float, *>) {
    // COUIPanelPressHelper.startAnim: bgAlpha 0 -> 1, 200ms, COUIEaseInterpolator.
    launch { pressAlpha.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 200, easing = CouiEaseEasing)) }
}

private fun CoroutineScope.animateHandlePressRelease(pressAlpha: Animatable<Float, *>) {
    // COUIPanelPressHelper.endAnim: bgAlpha -> 0, 200ms, COUIEaseInterpolator.
    launch { pressAlpha.animateTo(targetValue = 0f, animationSpec = tween(durationMillis = 200, easing = CouiEaseEasing)) }
}

/**
 * Height of the transparent drag strip left in place when a panel hides its drag handle.
 * COUI panels that ship no drag view (`coui_panel_content_layout` with a toolbar only) still start
 * their toolbar one top inset below the panel edge.
 */
private val HiddenHandleStripHeight = 11.dp

/**
 * Drag handle strip at the top of the sheet, matching the COUI panel drag view: a fixed
 * capsule bar that never deforms; pressing or dragging fades in a rounded press background
 * centered behind it. Drag amounts are forwarded into [dragSnapChannel].
 *
 * Press/release fading is delegated to [animateHandlePressDown] / [animateHandlePressRelease]
 * so the same launch is not rewritten in each of the four entry points
 * (tap-press, tap-release, drag-start, drag-stop).
 */
@Composable
private fun DragHandleArea(
    dragHandleColor: Color,
    showDragHandle: Boolean,
    draggable: Boolean,
    pressAlpha: Animatable<Float, *>,
    coroutineScope: CoroutineScope,
    headerBottomPadding: Dp = 0.dp,
    toolbar: @Composable () -> Unit,
) {
    val squircleEnabled = isSquircleEnabled()
    val handleShape = remember(squircleEnabled) { CapsuleOutlineShape(squircleEnabled = squircleEnabled) }
    val pressShape = remember(squircleEnabled) { SquircleShape(16.dp, squircleEnabled = squircleEnabled) }
    // COUI couiColorPress has no dedicated scheme slot; derive it from onSurface.
    val pressColor = COUITheme.colorScheme.onSurface.copy(alpha = 0.12f)

    // COUI panels without a visible handle still reserve a strip at the top, so the first content
    // row keeps the same offset from the panel edge as a handled panel.
    // With a handle the toolbar starts 16dp below the panel edge (coui_panel_view_layout.xml); the
    // 36x4dp bar sits 4dp from the top and its 70x20dp press background may overflow the strip.
    val stripHeight = if (showDragHandle) 16.dp else HiddenHandleStripHeight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (showDragHandle && draggable) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stripHeight)
                .then(
                    if (showDragHandle && draggable) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures(onPress = {
                                coroutineScope.animateHandlePressDown(pressAlpha)
                                tryAwaitRelease()
                                coroutineScope.animateHandlePressRelease(pressAlpha)
                            })
                        }
                    } else Modifier,
                )
                .padding(top = if (showDragHandle) 4.dp else 0.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (showDragHandle) {
                // COUI press feedback background, faded in/out while the handle is touched.
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(20.dp)
                        .clip(pressShape)
                        .drawBehind {
                            drawRect(pressColor.copy(alpha = pressColor.alpha * pressAlpha.value))
                        },
                )
                // COUI drag bar: a fixed continuous-curve capsule, no press deformation.
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(handleShape)
                        .drawBehind {
                            drawRect(dragHandleColor)
                        },
                )
            }
        }
        toolbar()
        if (headerBottomPadding > 0.dp) {
            Spacer(Modifier.height(headerBottomPadding))
        }
    }
}

/** Vertical padding applied to the centered title block inside [TitleAndActionsRow]. */
private val SheetTitlePaddingVertical = 12.dp

/**
 * Single-row panel toolbar aligned with `upstream/coui17` (`Widget.COUI.Toolbar.Panel`):
 * optional [startAction] at the start, optional [endAction] at the end, and a horizontally
 * centered [title] (with optional [subtitle] stacked below it) symmetrically bounded clear of
 * both actions.
 */
@Composable
private fun TitleAndActionsRow(
    title: String?,
    subtitle: String?,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
) {
    Layout(
        content = {
            Box { startAction?.invoke() }
            Box { endAction?.invoke() }
            Box {
                if (title != null || subtitle != null) {
                    Column(
                        modifier = Modifier.padding(vertical = SheetTitlePaddingVertical, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (title != null) {
                            Text(
                                text = title,
                                color = COUITheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                // Widget.COUI.Toolbar.Panel title: up to two lines, textFontWeight 550
                                // (sans-serif-medium overridden by the inherited weight on API 28+).
                                maxLines = 2,
                                style = COUITheme.textStyles.title4.copy(fontWeight = FontWeight(550)),
                            )
                        }
                        if (subtitle != null) {
                            if (title != null) {
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                text = subtitle,
                                color = COUITheme.colorScheme.onSurfaceVariantSummary,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                                style = COUITheme.textStyles.footnote2,
                            )
                        }
                    }
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BottomSheetDefaults.HeaderHeight),
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val startPlaceable = measurables[0].measure(loose)
        val endPlaceable = measurables[1].measure(loose)
        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            startPlaceable.width + endPlaceable.width
        }
        val side = maxOf(startPlaceable.width, endPlaceable.width)
        val titlePlaceable = measurables[2].measure(
            loose.copy(maxWidth = (width - 2 * side).coerceAtLeast(0)),
        )
        val height = maxOf(
            constraints.minHeight,
            startPlaceable.height,
            endPlaceable.height,
            titlePlaceable.height,
        )
        layout(width, height) {
            startPlaceable.placeRelative(0, (height - startPlaceable.height) / 2)
            endPlaceable.placeRelative(width - endPlaceable.width, (height - endPlaceable.height) / 2)
            titlePlaceable.placeRelative((width - titlePlaceable.width) / 2, (height - titlePlaceable.height) / 2)
        }
    }
}

/**
 * Settles the gesture to the first fully hidden position and fades out the remaining scrim.
 */
private suspend fun animateDismissOffScreen(
    dragOffsetY: Animatable<Float, *>,
    sheetHeightPx: Int,
    windowHeightPx: Float,
    dimAlpha: MutableFloatState,
    velocity: Float = 0f,
    onDismiss: () -> Unit,
) {
    val sheetHeight = sheetHeightPx.takeIf { it > 0 }?.toFloat() ?: windowHeightPx
    val startOffset = dragOffsetY.value
    val startAlpha = dimAlpha.floatValue
    val fadeSpanPx = sheetHeight - startOffset
    // COUIBottomSheetBehavior.startSettleRunnable(STATE_HIDDEN): response 0.18 + 0.19 × the share
    // of the parent still covered by the panel at release, so a panel dragged further leaves faster.
    val remainingFraction = if (windowHeightPx > 0f && sheetHeight > 0f) {
        ((sheetHeight - startOffset) / windowHeightPx).coerceIn(0f, 1f)
    } else {
        1f
    }
    if (fadeSpanPx > 0f) {
        dragOffsetY.animateTo(
            targetValue = sheetHeight,
            animationSpec = folmeSpring(damping = 1f, response = 0.18f + 0.19f * remainingFraction),
            initialVelocity = velocity,
        ) {
            val progress = ((value - startOffset) / fadeSpanPx).coerceIn(0f, 1f)
            dimAlpha.floatValue = startAlpha * (1f - progress)
        }
    }
    dimAlpha.floatValue = 0f
    onDismiss()
}

/** `color/coui_color_controls_light` (`#29000000`), the light-mode drag handle tint. */
private val DragHandleColorLight = Color(0x29000000)

/** `color/coui_color_controls_dark` (`#40ffffff`), the dark-mode drag handle tint. */
private val DragHandleColorDark = Color(0x40FFFFFF)

object BottomSheetDefaults {

    /**
     * The default background color of the bottom sheet. COUI tints the panel with
     * `couiColorSurface`, which the `background` slot matches in both modes.
     *
     * The sheet is not filled with it unless the glass pass is unavailable; on Android 13+ the
     * surface is a blur tinted by [blurColors].
     */
    @Composable
    fun backgroundColor() = COUITheme.colorScheme.background

    /**
     * The spring `COUIBottomSheetDialog.createContentChangeSpringAnimation()` builds for a panel
     * whose content changes height: `SPRING_ANIM_CONTENT_CHANGE_RESPONSE` (0.4s), bounce 0 and
     * `SPRING_ANIM_CONTENT_CHANGE_MINIMUM_VISIBLE_CHANGE` (95). The native dialog only exposes it
     * as a factory for callers that animate their own content, so it is not applied to the sheet.
     */
    val ContentChangeSpring: SpringSpec<Float> = folmeSpring(
        damping = 1f,
        response = 0.4f,
        visibilityThreshold = 95f,
    )

    /**
     * The panel blur radius, in px as the platform declares it.
     *
     * `COUIBottomSheetDialog.initBlurParams()` reads `coui_bottomdialog_blur_radius` (400) straight
     * from `Resources.getInteger` and hands it to the blur shader, which works in device pixels.
     * [blurRadius] converts it to the dp the Compose blur takes, so the strength stays the same
     * fraction of the screen on any density.
     */
    val NativeBlurRadiusPx = 400f

    /**
     * [NativeBlurRadiusPx] expressed in dp for the current display, clamped to
     * [BlurDefaults.MaxBlurRadius].
     *
     * Full strength, like the native panel: on a ColorOS 17 device panel the flat part varies by
     * about one level over a page that varies by 23.
     */
    @Composable
    fun blurRadius(): Float {
        val density = LocalDensity.current.density
        return (NativeBlurRadiusPx / density).coerceIn(0f, BlurDefaults.MaxBlurRadius)
    }

    /**
     * The tint of the light panel over its blur.
     *
     * The native recipe is `coui_bottomdialog_list_blend_blur_light` (`#376E6E6E`) and
     * `coui_bottomdialog_list_mix_blur_light` (`#DCC8C8C8`), handed to
     * `OplusBlurParam.setMaterialParams`, which weighs them as material params rather than
     * compositing them — stacked with `SrcOver` the two greys could never reach the live panel's
     * (240,240,240). [io.github.suqi8.coui.kmp.blur.textureBlur] only has `SrcOver`, so the layer is
     * fitted to the measured output instead: a neutral grey at the native mix's 86% weight, which
     * lands on 240 over a light page and lets the blurred page tint the remaining 14%.
     */
    val BlurColorsLight: List<BlendColorEntry> = listOf(
        BlendColorEntry(color = Color(0xDCF3F3F3)),
    )

    /**
     * The tint of the dark panel over its blur: the native recipe itself, not a fit.
     *
     * `COUIBottomSheetDialog.applyBlurParams()` sets mode 2 in night mode with
     * `coui_bottomdialog_list_blend_blur_dark` (`#B30F0F0F`) and
     * `coui_bottomdialog_list_mix_blur_dark` (`#A4515151`), which BlurService's composite shader
     * reads as "luminosity + dodge" — see `DialogDefaults.BlurColorsDark`. The panel keeps the
     * page's hue at a dark luminance, so content behind it shows through as colour, and over the
     * dark page it lands on the measured (22,22,22).
     */
    val BlurColorsDark: List<BlendColorEntry> = listOf(
        BlendColorEntry(color = Color(0xB30F0F0F), mode = BlurBlendMode.Luminosity),
        BlendColorEntry(color = Color(0xA4515151), mode = BlurBlendMode.ColorDodge),
    )

    /**
     * [BlurColorsLight] or, in dark theme, [BlurColorsDark] behind a `windowDimming` layer.
     *
     * The platform blurs what lies under the panel's window, and the dim layer is one of those
     * layers, so the native recipe works on the dimmed page: over the gallery's grey dark page the
     * undimmed input lands the panel on (85,85,85) instead of the system's ~(40,40,40). Blurring then
     * dimming equals dimming then blurring, so the dim leads the layer list. The light layers are
     * fitted to the measured output, which already carries the dim, and stay as they are.
     */
    @Composable
    fun blurColors(): List<BlendColorEntry> {
        val isDark = COUITheme.colorScheme.background.luminance() < 0.5f
        if (!isDark) return BlurColorsLight
        val dim = COUITheme.colorScheme.windowDimming
        return remember(dim) { listOf(BlendColorEntry(color = dim)) + BlurColorsDark }
    }

    /**
     * The `u_commonArray[10]` corner weight of a panel.
     *
     * `COUIBottomSheetDialog` feeds the shadow-edge shader `R.dimen.weight_16_1_large` = 3.0, and
     * the panel silhouette is drawn at the same weight, so the shader's corner geometry agrees with
     * the drawn outline.
     */
    val CornerWeight = SquircleDefaults.WeightLarge

    /**
     * The default material edge of the panel.
     *
     * `COUIBottomSheetDialog.applyShadowEdgeParams()` uses the `EDGE_STYLE_2` gradient with
     * `SHADOW_STYLE_2`, a 2dp / 0.15 rim with a 0.1 inner-shadow fade in dark mode and 4dp / 0.8
     * with 0.4 in light mode.
     */
    @Composable
    fun stroke(): MaterialStrokeParams = if (COUITheme.colorScheme.background.luminance() < 0.5f) {
        MaterialStrokeParams(
            edgeAlpha = 0.15f,
            edgeWidth = 2.dp,
            shadowFadeIn = 0.1f,
        )
    } else {
        MaterialStrokeParams(
            edgeAlpha = 0.8f,
            edgeWidth = 4.dp,
            shadowFadeIn = 0.4f,
        )
    }

    /**
     * The default color of the drag handle.
     *
     * `coui_panel_view_layout` tints `drag_img` with `panelDragViewTintColor`, which resolves to
     * `?attr/couiColorControls`: `#29000000` in light mode and `#40ffffff` in dark mode. The
     * `coui_panel_bar_view_color` of `COUIPanelBarView` (`#ccbdbdbd` at night) belongs to the
     * tiny-screen layout, which hosts that view instead of the image.
     */
    @Composable
    fun dragHandleColor(): Color {
        val dark = COUITheme.colorScheme.background.luminance() < 0.5f
        return if (dark) DragHandleColorDark else DragHandleColorLight
    }

    /**
     * The default corner radius of the top corners of the bottom sheet.
     *
     * `COUIBottomSheetDialog` resolves it in the constructor's tail: on
     * `COUIVersionUtil.getOSVersionCode() > 37` it takes
     * `R.dimen.coui_round_corner_xxxxl_radius_large_16_1` = 45dp, otherwise the 16-era
     * `R.dimen.coui_round_corner_xxxxl` = 32dp, and feeds the same value to
     * `COUIShadowEdgeDrawable.setWeight(R.dimen.weight_16_1_large)` = 3.0 plus
     * `setCornerType(2)`. The value is therefore identical to the dialog panel's, and so is
     * [CornerWeight]. The bottom corners stay square, matching the outline COUI extends
     * off-screen.
     */
    val cornerRadius = 45.dp

    /**
     * The default maximum width cap of the bottom sheet. Unbounded by default: the effective
     * width is governed by the COUI responsive layout grid (full width on compact windows,
     * a 6-column grid span on medium/expanded windows). Pass a finite value to cap it further.
     */
    val maxWidth = Dp.Infinity

    /**
     * The default margin outside the bottom sheet.
     */
    val outsideMargin = DpSize(0.dp, 0.dp)

    /**
     * The default margin inside the bottom sheet: 16dp on ColorOS 17.
     */
    val insideMargin = DpSize(16.dp, 0.dp)

    /**
     * Gap between the toolbar and the title: 80px = 3dp.
     */
    val TitleTopGap = 3.dp

    /**
     * Ink height of the 28sp title: 105px = 27dp.
     */
    val TitleHeight = 27.dp

    /**
     * Gap below the title: 29px = 12dp.
     */
    val TitleBottomGap = 12.dp

    /**
     * Legacy toolbar button rim constant; prefer [toolbarButtonStroke], which resolves ColorOS 17's
     * `FRAMEWORK_CAPSULE_PARAMS_8` / `FRAMEWORK_CIRCLE_PARAMS_4` by theme.
     */
    val ToolbarButtonStroke: MaterialStrokeParams = MaterialStrokeParams(
        edgeAlpha = 0.5f,
        edgeWidth = 2.dp,
        shadowFadeIn = 0.03f,
    )

    /**
     * `ToolbarMaterialEffectDelegate.applyBlurWindowBackground` (`mIsDrawableMaterialEffect = true`):
     * `FRAMEWORK_CAPSULE_PARAMS_8` / `FRAMEWORK_CIRCLE_PARAMS_4` — `0.8f / 1.8dp / fadeIn 0.1f / fadeOut 0f`
     * in light mode and `0.15f / 1.8dp / fadeIn 0.01f / fadeOut 0f` in dark mode.
     */
    fun toolbarButtonStroke(isDark: Boolean): MaterialStrokeParams = if (isDark) {
        MaterialStrokeParams(
            edgeAlpha = 0.15f,
            edgeWidth = 1.8.dp,
            shadowFadeIn = 0.01f,
            shadowFadeOut = 0f,
        )
    } else {
        MaterialStrokeParams(
            edgeAlpha = 0.8f,
            edgeWidth = 1.8.dp,
            shadowFadeIn = 0.1f,
            shadowFadeOut = 0f,
        )
    }

    /**
     * The visible padding the panel adds under its content, on top of [insideMargin]: none.
     *
     * `COUIBottomSheetDialog.updatePaddingBottom()` does pad the sheet frame by
     * `dimen/coui_panel_padding_bottom` = 60dp on phones, but `COUIBottomSheetBehavior` places the
     * frame at `parentHeight - (height - panelPaddingBottom)` (`fitToContentsOffset`), so those
     * 60dp hang below the screen edge and the content ends flush with it. Measured on ColorOS 17,
     * the frame overruns the screen by exactly 60dp. This sheet fills a pull-up with its own
     * backdrop instead, so it has nothing to hang off-screen.
     */
    val PanelPaddingBottom = 0.dp

    /**
     * How far the panel has to be dragged down, as a fraction of its own height, before releasing
     * it dismisses the sheet.
     *
     * `COUIBottomSheetBehavior` only releases a panel that already sits below its collapsed (peek)
     * offset and then travels another half peek, which on a tall panel means dragging almost all of
     * it off-screen — the gesture reads as unable to close it. Half the panel is the point where
     * the drag stops looking like a scroll and starts looking like a dismissal.
     */
    val DismissOffsetFraction = 0.5f

    /**
     * The height of the title row, `toolbar_min_height` = 52dp for panel toolbars.
     *
     * A COUI panel's title bar is a `COUIToolbar` laid out at this fixed height, so the action
     * buttons sit on the panel's vertical centre line rather than on a padding-derived row. With the
     * 10dp top strip the buttons' centre lands 36dp below the panel edge, as measured on a ColorOS
     * 17.0.1 phone (Clock's new-alarm panel). `COUIListBottomSheetDialog` alone uses 50dp
     * (`coui_list_dialog_toolbar_height`).
     */
    val HeaderHeight = 50.dp

    /** The room a panel of maximum height leaves between its top edge and the status bar. */
    val MaxHeightTopGap = 8.dp

    /**
     * Height of the top transparent fading edge applied to scrolled sheet content.
     */
    val TopScrollFadeHeight = 20.dp

    /**
     * The side inset of the title row, `toolbar_center_menu_padding_horizontal_compat` = 16dp in
     * `values-v37`.
     */
    val HeaderHorizontalPadding = 16.dp

    /**
     * The size of a header action button, `coui_action_menu_item_min_width` = 40dp in
     * `values-v37` (it drops from the 48dp of the pre-API-37 builds).
     */
    val ActionButtonSize = 40.dp

    /**
     * The icon inside a header action button, 24dp — 60% of [ActionButtonSize], inset 8dp.
     */
    val ActionButtonIconSize = 24.dp

    /**
     * The gap between two action buttons on the same side,
     * `coui_actionbar_menuitemview_item_spacing` = 10dp in `values-v37`.
     */
    val ActionButtonSpacing = 10.dp

    /**
     * The press wash of a header action button, `?couiColorPress` = `#1F000000` in light theme.
     *
     * `ToolbarMaterialEffectDelegate` gives the item a transparent `ColorDrawable(0)` background
     * and paints this wash — as a **circle** of radius `min(w, h) / 2`, i.e. 20dp on a 40dp button —
     * only while it is pressed. A COUI toolbar action has no resting fill.
     */
    @Composable
    fun actionButtonPressColor(): Color = if (COUITheme.colorScheme.background.luminance() < 0.5f) {
        Color(0x33FFFFFF)
    } else {
        Color(0x1F000000)
    }

    /**
     * The resting disc of a header action button, `?attr/couiColorControls` — the same circle the
     * platform paints behind a close cross (`coui_ic_toptips_close`, #29000000 light / #40FFFFFF
     * dark).
     *
     * The toolbar item itself carries no fill; on a light panel its `TYPE_FRAMEWORK_CIRCLE_1` rim is
     * a 1.9dp white line at alpha 0.2, which measures +2 of 255 against the panel and reads as no
     * circle at all. The disc is what makes the pair read as buttons.
     */
    @Composable
    fun actionButtonContainerColor(): Color = if (COUITheme.colorScheme.background.luminance() < 0.5f) {
        Color(0x40FFFFFF)
    } else {
        Color(0x29000000)
    }
}

/**
 * A header action button of a COUI panel, i.e. the tick / cross / icon button in the toolbar.
 *
 * @param onClick Invoked when the button is clicked.
 * @param modifier The modifier to be applied to the button.
 * @param enabled Whether the button accepts input.
 * @param content The icon, usually a 24dp [androidx.compose.material3.Icon] or a COUI icon.
 */
@Composable
fun SheetActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    SheetToolbarButtonSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isCapsule = false,
    ) {
        Box(
            modifier = Modifier.size(BottomSheetDefaults.ActionButtonSize),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides sheetToolbarForeground(enabled), content = content)
        }
    }
}

/**
 * Label of the default [SheetCloseCapsule]. Apps provide a localized string (e.g. from their own
 * resources) so the capsule is not stuck with the hard-coded Chinese label.
 */
val LocalSheetCloseLabel = androidx.compose.runtime.staticCompositionLocalOf { "关闭" }

/**
 * The capsule close button in the panel toolbar: 40dp height, full radius.
 *
 * @param onClick Invoked when the button is clicked.
 * @param modifier The modifier to be applied to the button.
 * @param text The button label, defaults to [LocalSheetCloseLabel] (`"关闭"` unless the app
 *   provides a localized label).
 * @param enabled Whether the button accepts input.
 */
@Composable
fun SheetCloseCapsule(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = LocalSheetCloseLabel.current,
    enabled: Boolean = true,
) {
    SheetActionCapsule(text = text, onClick = onClick, modifier = modifier, enabled = enabled)
}

/** A labeled glass action in the sheet toolbar, using the same material as its close button. */
@Composable
fun SheetActionCapsule(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    SheetToolbarButtonSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isCapsule = true,
    ) {
        Box(
            modifier = Modifier
                .height(BottomSheetDefaults.ActionButtonSize)
                // 16dp a side keeps the capsule at the native 60dp for a two-character label.
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = TrimmedTitleLineHeightStyle,
                fontSize = 14.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                color = sheetToolbarForeground(enabled),
            )
        }
    }
}

@Composable
private fun sheetToolbarForeground(enabled: Boolean): Color {
    val dark = COUITheme.colorScheme.background.luminance() < 0.5f
    val foreground = if (dark) Color(0xE6FFFFFF) else Color(0xE6000000)
    return if (enabled) foreground else foreground.copy(alpha = foreground.alpha * 0.38f)
}

/** `COUIMaskEffectDrawable`: quick taps reach 70% press wash before fading out. */
private const val TOOLBAR_BUTTON_MIN_WASH_PROGRESS = 0.7f

private class ToolbarButtonWashThresholdReached : CancellationException()

/**
 * The toolbar button surface shared by [SheetActionButton] and [SheetActionCapsule], aligned with
 * ColorOS 17's `ToolbarMaterialEffectDelegate` (`setIsDrawableMaterialEffect(true)` in
 * `COUIPanelFragment`):
 * - `BLUR_WINDOW_VIEW_BG_COLOR_DARK` (`#333333`) / `_LIGHT` (`#F0F0F0`) on blurred panels, and
 *   `PANEL_FALLBACK_OVERLAY_COLOR_DARK` (`#33FFFFFF`) / `_LIGHT` (`#1A000000`) over
 *   `couiColorSurfaceWithCard` when blur is disabled;
 * - `FRAMEWORK_CAPSULE_PARAMS_8` (`EDGE_STYLE_0` / `SHADOW_STYLE_0`) for capsules and
 *   `FRAMEWORK_CIRCLE_PARAMS_4` (`EDGE_STYLE_1` / `SHADOW_STYLE_1`) for circular buttons;
 * - `COUIViewTouchAnimator` (`deformation + rubber + pressScale`) with
 *   `COUISpotLightEffect.TYPE_OPAQUE_SMALL_2`, leaving vertical drags unconsumed so dragging past
 *   touch slop still pulls the panel itself.
 */
@Composable
internal fun SheetToolbarButtonSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isCapsule: Boolean = true,
    content: @Composable () -> Unit,
) {
    val isDark = COUITheme.colorScheme.background.luminance() < 0.5f
    val glass = LocalWindowSheetGlass.current
    val blurActive = isBlurEnabled() && LocalBackdrop.current != null
    val fill = if (blurActive) {
        if (isDark) Color(0xFF333333) else Color(0xFFF0F0F0)
    } else {
        val overlay = if (isDark) Color(0x33FFFFFF) else Color(0x1A000000)
        overlay.compositeOver(COUITheme.colorScheme.surfaceContainer)
    }
    val squircleEnabled = isSquircleEnabled()
    val buttonShape = remember(isCapsule, squircleEnabled) {
        if (isCapsule) CapsuleOutlineShape(squircleEnabled = squircleEnabled) else CircleShape
    }
    val haloShader = rememberToolbarHaloShader()
    val touchMotion = rememberCOUITouchMotionState()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedFromInteraction by interactionSource.collectIsPressedAsState()
    val pressed = enabled && (isPressedFromInteraction || touchMotion.values.value.pressed)
    val wash = remember { Animatable(0f) }
    LaunchedEffect(enabled, pressed) {
        val springSpec = folmeSpring<Float>(damping = 1f, response = 0.3f)
        if (!enabled) {
            wash.snapTo(0f)
        } else if (pressed) {
            wash.animateTo(1f, springSpec)
        } else if (wash.value > 0f) {
            if (wash.value < TOOLBAR_BUTTON_MIN_WASH_PROGRESS) {
                try {
                    wash.animateTo(1f, springSpec) {
                        if (value >= TOOLBAR_BUTTON_MIN_WASH_PROGRESS) throw ToolbarButtonWashThresholdReached()
                    }
                } catch (_: ToolbarButtonWashThresholdReached) {
                    // Reached minimum visible flash; proceed to fade-out.
                }
            }
            wash.animateTo(0f, springSpec)
        }
    }
    val pressFraction = wash.value.coerceIn(0f, 1f)
    val haloAlpha = (if (isDark) 0.05f else 0.06f) * (1f - pressFraction)
    val halo = Shadow(
        radius = 12.dp,
        color = if (isDark) Color.White else Color.Black,
        offset = DpOffset(0.dp, 4.dp),
        alpha = haloAlpha,
    )
    val pressColor = BottomSheetDefaults.actionButtonPressColor()
    val baseStroke = BottomSheetDefaults.toolbarButtonStroke(isDark)
    val stroke = baseStroke.copy(edgeAlpha = baseStroke.edgeAlpha * (1f - pressFraction))
    val currentOnClick by rememberUpdatedState(onClick)

    val surfaceChain = Modifier
        .then(
            if (blurActive && haloAlpha > 0f) {
                if (haloShader != null) {
                    Modifier.ditheredHalo(haloShader, halo, continuousCurve = isCapsule && squircleEnabled)
                } else {
                    Modifier
                        .drawWithContent {
                            val outlinePath = Path().apply {
                                addOutline(buttonShape.createOutline(size, layoutDirection, this@drawWithContent))
                            }
                            clipPath(outlinePath, ClipOp.Difference) { this@drawWithContent.drawContent() }
                            this@drawWithContent.drawContent()
                        }
                        .dropShadow(buttonShape, halo)
                }
            } else {
                Modifier
            },
        )
        .clip(buttonShape)
        .then(
            if (glass != null) {
                val tint = if (isDark) Color(0xBF333333) else Color(0x99F0F0F0)
                with(glass) { Modifier.sample(fallback = fill, tint = tint) }
            } else {
                Modifier.background(fill)
            },
        )
        .drawBehind {
            if (pressFraction > 0f) {
                drawRect(color = pressColor.copy(alpha = pressColor.alpha * pressFraction))
            }
        }
        .then(
            if (blurActive) {
                Modifier.materialShadowEdgeBySize(
                    stroke = stroke,
                    cornerWeightFor = { width, height ->
                        if (!isCapsule) {
                            2f
                        } else if (squircleEnabled) {
                            capsuleRimCornerWeight(width, height, height / 2f, squircleEnabled = true)
                        } else {
                            MaterialShadowEdgeDefaults.CapsuleCornerWeight
                        }
                    },
                    edgeStyle = if (isCapsule) GradientStrokeStyle.EDGE_STYLE_0 else GradientStrokeStyle.EDGE_STYLE_1,
                    shadowStyle = if (isCapsule) InnerShadowStyle.SHADOW_STYLE_0 else InnerShadowStyle.SHADOW_STYLE_1,
                )
            } else {
                Modifier
            },
        )

    Box(
        modifier = modifier
            .couiTouchMotion(
                enabled = enabled,
                motionState = touchMotion,
                pressScaleEnabled = true,
                consumeDrag = false,
                shape = buttonShape,
                lightParams = SpotLightDefaults.opaqueSmall2(isDark),
                lightEnabled = enabled && blurActive,
                surface = surfaceChain,
            )
            .then(
                if (enabled) {
                    Modifier.clickable(
                        role = Role.Button,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { currentOnClick() },
                    )
                } else {
                    Modifier.semantics {
                        role = Role.Button
                        disabled()
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun rememberToolbarHaloShader(): RuntimeShader? {
    if (!isRuntimeShaderSupported()) return null
    return remember { runCatching { RuntimeShader(TOOLBAR_HALO_SHADER) }.getOrNull() }
}

/** Skia's blur-radius-to-sigma factor, `1 / sqrt(3)`. */
private const val BLUR_RADIUS_TO_SIGMA = 0.57735f

private const val TOOLBAR_HALO_SHADER = """
    uniform float2 size;
    uniform float2 offset;
    uniform float sigma;
    uniform float aa;
    uniform float4 color;
    uniform float continuousCurve;

    float couiSegmentCapsuleDelta(float2 p, float2 b) {
        if (b.x <= b.y) {
            return 0.0;
        }
        float R = b.y;
        float s = b.x - abs(p.x);
        float tail = min(1.5, b.x / R);
        float s0 = 0.2250555 * R;
        float s1 = tail * R;
        if (s <= s0 || s >= s1) {
            return 0.0;
        }
        float u = (s - s0) / (s1 - s0);
        float u2_1u2 = u * u * (1.0 - u) * (1.0 - u);
        return u2_1u2 * (0.003318 + u * (1.529298 - 1.888829 * u)) * R;
    }

    float sdCapsule(float2 p, float2 halfSize) {
        float r = min(halfSize.x, halfSize.y);
        float2 q = abs(p) - halfSize + r;
        float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
        if (continuousCurve > 0.5) {
            d += couiSegmentCapsuleDelta(p, halfSize);
        }
        return d;
    }

    float erfApprox(float x) {
        float x2 = x * x;
        float t = 0.147 * x2;
        float v = sqrt(1.0 - exp(-x2 * (1.2732395 + t) / (1.0 + t)));
        return x < 0.0 ? -v : v;
    }

    float ign(float2 p) {
        return fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715))));
    }

    half4 main(float2 xy) {
        float2 halfSize = size * 0.5;
        float shadow = 0.5 - 0.5 * erfApprox(sdCapsule(xy - halfSize - offset, halfSize) / (sigma * 1.41421356));
        float outside = smoothstep(-aa, aa, sdCapsule(xy - halfSize, halfSize));
        float a = shadow * outside * color.a;
        // Dither only where the halo is, so the noise never lifts the panel around it.
        a += (ign(xy) - 0.5) * (2.0 / 255.0) * step(0.5 / 255.0, a);
        a = clamp(a, 0.0, 1.0);
        return half4(half3(color.rgb) * a, a);
    }
"""

private fun Modifier.ditheredHalo(
    shader: RuntimeShader,
    halo: Shadow,
    continuousCurve: Boolean = true,
): Modifier = drawWithCache {
    val sigma = halo.radius.toPx() * BLUR_RADIUS_TO_SIGMA
    val offsetX = halo.offset.x.toPx()
    val offsetY = halo.offset.y.toPx()
    // Three sigma past the furthest edge, where the Gaussian is below 0.2% of its peak.
    val extent = 3f * sigma + maxOf(abs(offsetX), abs(offsetY))
    shader.setFloatUniform("size", size.width, size.height)
    shader.setFloatUniform("offset", offsetX, offsetY)
    shader.setFloatUniform("sigma", sigma)
    shader.setFloatUniform("aa", 1f)
    shader.setFloatUniform("color", halo.color.red, halo.color.green, halo.color.blue, halo.alpha)
    shader.setFloatUniform("continuousCurve", if (continuousCurve) 1f else 0f)
    val brush = shader.asBrush()
    onDrawBehind {
        drawRect(
            brush = brush,
            topLeft = Offset(-extent, -extent),
            size = Size(size.width + 2f * extent, size.height + 2f * extent),
        )
    }
}

private val TrimmedTitleLineHeightStyle: TextStyle = TextStyle(
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)
