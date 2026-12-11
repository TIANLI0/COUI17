// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.InternalCouiBlurApi
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.blur.isLayeredBackdrop
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import kotlin.math.roundToInt

/**
 * Pure pixel-space math for collapsing hero headers that dock a sticky segment bar into a
 * two-row top app bar with an optional post-dock tail offset.
 */
object TwoStageHeaderCollapseMath {

    /**
     * Consumes upward scroll ([deltaY] < 0) against remaining header collapse distance.
     *
     * @return `(nextCollapsePx, consumedDeltaY)` where `consumedDeltaY <= 0f`.
     */
    fun collapseDelta(
        currentCollapsePx: Float,
        maxCollapsePx: Float,
        deltaY: Float,
    ): Pair<Float, Float> {
        val clampedCurrent = currentCollapsePx.coerceIn(0f, maxCollapsePx.coerceAtLeast(0f))
        if (maxCollapsePx <= 0f || deltaY >= 0f) return clampedCurrent to 0f
        val remaining = (maxCollapsePx - clampedCurrent).coerceAtLeast(0f)
        if (remaining <= 0f) return clampedCurrent to 0f
        val consume = minOf(-deltaY, remaining)
        return (clampedCurrent + consume) to -consume
    }

    /**
     * Consumes downward scroll ([deltaY] > 0) to expand a collapsed header back toward `0f`.
     *
     * @return `(nextCollapsePx, consumedDeltaY)` where `consumedDeltaY >= 0f`.
     */
    fun expandDelta(
        currentCollapsePx: Float,
        deltaY: Float,
    ): Pair<Float, Float> {
        val clampedCurrent = currentCollapsePx.coerceAtLeast(0f)
        if (clampedCurrent <= 0f || deltaY <= 0f) return clampedCurrent to 0f
        val consume = minOf(deltaY, clampedCurrent)
        return (clampedCurrent - consume) to consume
    }

    /**
     * Two-stage downward expansion ([deltaY] > 0): restores [currentTailOffsetPx] (extra header
     * content scrolled past the docking threshold) first, then applies any remaining delta to
     * expand [currentCollapsePx].
     *
     * @return `Triple(nextCollapsePx, nextTailOffsetPx, consumedDeltaY)`.
     */
    fun expandTwoStage(
        currentCollapsePx: Float,
        currentTailOffsetPx: Float,
        deltaY: Float,
    ): Triple<Float, Float, Float> {
        val clampedCollapse = currentCollapsePx.coerceAtLeast(0f)
        val clampedTail = currentTailOffsetPx.coerceAtLeast(0f)
        if (deltaY <= 0f || (clampedCollapse <= 0f && clampedTail <= 0f)) {
            return Triple(clampedCollapse, clampedTail, 0f)
        }
        val tailConsumed = minOf(deltaY, clampedTail)
        val nextTail = clampedTail - tailConsumed
        val remaining = deltaY - tailConsumed
        val collapseConsumed = minOf(remaining, clampedCollapse)
        val nextCollapse = clampedCollapse - collapseConsumed
        return Triple(nextCollapse, nextTail, tailConsumed + collapseConsumed)
    }

    /**
     * Linear docking proximity (`0f..1f`) across the final [rampPx] pixels before
     * [headerCollapsePx] reaches [dockCollapsePx], used to drive a zero-dip single-to-two-row
     * top-bar material crossfade. Returns `1f` when [dockCollapsePx] <= 0.
     */
    fun dockFraction(
        headerCollapsePx: Float,
        dockCollapsePx: Float,
        rampPx: Float,
    ): Float {
        if (dockCollapsePx <= 0f) return 1f
        if (rampPx <= 0f) return if (headerCollapsePx >= dockCollapsePx) 1f else 0f
        val start = (dockCollapsePx - rampPx).coerceAtLeast(0f)
        val span = dockCollapsePx - start
        if (span <= 0f) return if (headerCollapsePx >= dockCollapsePx) 1f else 0f
        return ((headerCollapsePx - start) / span).coerceIn(0f, 1f)
    }
}

/**
 * Zero-dip single-to-two-row glass top-bar underlay for pages with a collapsible header and a
 * sticky segment row (such as profile or hero-banner screens).
 *
 * Draws a single-row [AppBarBlurOverlay] (`statusBarTop + firstRowHeight`) underneath a two-row
 * [TwoRowTopAppBar] whose slots are empty height-matched [Spacer]s. As [row2Alpha] rises toward
 * [row1Alpha], the single-row overlay scales by [TwoRowTopAppBarDefaults.zeroDipCrossfadeBottomAlpha]
 * so the combined row-1 coverage never dips and seamlessly hands off to the continuous two-row
 * material.
 *
 * Sets [LocalScrollToTopController] to `null` inside the underlay so taps over the empty second
 * row pass straight through to interactive header controls underneath while undocked.
 *
 * @param row1Alpha Draw-phase target alpha (`0f..1f`) for the first row and status bar.
 * @param row2Alpha Draw-phase alpha (`0f..1f`) for the full two-row material as the tab bar docks.
 * @param modifier Modifier applied to the outer container (matching the full two-row bar bounds).
 * @param twoRowBarModifier Optional modifier applied directly to the inner [TwoRowTopAppBar].
 * @param firstRowHeight Height of the first row below the status bar.
 * @param secondRowHeight Height of the docked second row, [TwoRowTopAppBarDefaults.SegmentSecondRowHeight]
 *   (40dp) by default.
 * @param containerColor Base colour of both material layers.
 * @param backdrop Backdrop sampled by both material layers; pass `null` to disable glass blur.
 * @param platformRenderer Whether the platform backdrop renderer may be used. Pass `false` when
 *   sampling an app-recorded `LayerBackdrop`.
 * @param defaultWindowInsetsPadding Whether to apply horizontal cutout and navigation-bar insets
 *   inside [TwoRowTopAppBar].
 */
@Composable
fun StickyTwoRowBarUnderlay(
    row1Alpha: () -> Float,
    row2Alpha: () -> Float,
    modifier: Modifier = Modifier,
    twoRowBarModifier: Modifier = Modifier,
    firstRowHeight: Dp = TwoRowTopAppBarDefaults.FirstRowHeight,
    secondRowHeight: Dp = TwoRowTopAppBarDefaults.SegmentSecondRowHeight,
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
    platformRenderer: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
) {
    val statusBarTop = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toDp()
    }
    val externalRecorder = LocalAppBarMaterialRecorder.current
    val effectivePlatformRenderer = platformRenderer && externalRecorder == null
    CompositionLocalProvider(
        LocalEdgeToEdge provides true,
        LocalScrollToTopController provides null,
        LocalAppBarMaterialRecorder provides null,
    ) {
        Box(
            modifier = modifier.then(
                if (externalRecorder != null && isBlurEnabled() && backdrop != null) {
                    Modifier.layerBackdrop(externalRecorder)
                } else {
                    Modifier
                },
            ),
        ) {
            AppBarBlurOverlay(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusBarTop + firstRowHeight),
                containerColor = containerColor,
                backdrop = backdrop,
                scrollFraction = {
                    TwoRowTopAppBarDefaults.zeroDipCrossfadeBottomAlpha(
                        targetAlpha = row1Alpha(),
                        topLayerAlpha = row2Alpha(),
                    )
                },
                platformRenderer = effectivePlatformRenderer,
            ) {}
            TwoRowTopAppBar(
                modifier = twoRowBarModifier.fillMaxWidth(),
                firstRowHeight = firstRowHeight,
                secondRowHeight = secondRowHeight,
                containerColor = containerColor,
                backdrop = backdrop,
                scrollFraction = row2Alpha,
                platformRenderer = effectivePlatformRenderer,
                defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                secondRow = {
                    Spacer(Modifier.fillMaxWidth().height(secondRowHeight))
                },
            ) {
                Spacer(Modifier.fillMaxWidth().height(firstRowHeight))
            }
        }
    }
}

/**
 * Root-level floating/sticky 40dp [TabRowWithContour] overlay designed to sit **outside** the
 * scrolling content's `layerBackdrop` (preventing backdrop self-sampling recursion) and track a
 * collapsible header via [offsetYPx] until docking in the second row of [StickyTwoRowBarUnderlay].
 *
 * Samples the external [backdrop] through [rememberAppBarVeiledBackdrop] driven by [row2Alpha],
 * matching [TwoRowSegmentTopAppBar]'s glass capsule appearance once docked.
 *
 * @param tabs The segment labels.
 * @param selectedTabIndex The currently selected segment index.
 * @param onTabSelected Invoked when a segment is selected while [interactive] is `true`.
 * @param offsetYPx Draw/layout-phase producer returning the bar's vertical offset in pixels from
 *   the top of the root container (clamped by the caller to the docked Y coordinate).
 * @param modifier Modifier applied to the overlay column.
 * @param row2Alpha Draw-phase alpha (`0f..1f`) passed to [rememberAppBarVeiledBackdrop].
 * @param containerColor Base colour used for the backdrop veil.
 * @param backdrop External page backdrop recorded outside this overlay; pass `null` to disable
 *   glass blur.
 * @param interactive Whether taps, drag selection, and touch motion are enabled.
 * @param horizontalPadding Horizontal margin applied around [TabRowWithContour],
 *   [TopAppBarDefaults.TitlePadding] (16dp) by default.
 * @param defaultWindowInsetsPadding Whether to apply horizontal display-cutout and navigation-bar
 *   insets.
 * @param commitOnRelease Whether drag selection commits [onTabSelected] on finger release.
 * @param tabTestTag Optional semantics test tag applied to [TabRowWithContour].
 * @param onTabReselected Optional callback when the active segment is tapped again.
 * @param onTabClick Optional callback when any segment is tapped without dragging.
 * @param tabModifier Optional modifier factory applied to each segment root node.
 * @param tabContent Optional custom composable slot for each segment.
 * @param belowTabsContent Optional content placed directly beneath the segment row (for example,
 *   an active filter summary bar).
 */
@Composable
fun StickySegmentTabBarOverlay(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    offsetYPx: () -> Float,
    modifier: Modifier = Modifier,
    row2Alpha: () -> Float = { 1f },
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
    interactive: Boolean = true,
    horizontalPadding: Dp = TopAppBarDefaults.TitlePadding,
    defaultWindowInsetsPadding: Boolean = true,
    commitOnRelease: Boolean = true,
    tabTestTag: String? = null,
    onTabReselected: ((Int) -> Unit)? = null,
    onTabClick: ((Int) -> Unit)? = null,
    tabModifier: ((index: Int) -> Modifier)? = null,
    tabContent: (@Composable (index: Int, label: String, selected: Boolean) -> Unit)? = null,
    belowTabsContent: @Composable () -> Unit = {},
) {
    val blurEnabled = isBlurEnabled()
    val effectiveBackdrop = if (blurEnabled) backdrop else null

    @OptIn(InternalCouiBlurApi::class)
    val alreadyRecorded = effectiveBackdrop?.isLayeredBackdrop() == true
    val veiledBackdrop = if (alreadyRecorded) {
        null
    } else {
        rememberAppBarVeiledBackdrop(
            scrollFraction = row2Alpha,
            containerColor = containerColor,
            backdrop = effectiveBackdrop,
        )
    }
    val activeBackdrop = if (blurEnabled) (veiledBackdrop ?: effectiveBackdrop) else null
    val glass = activeBackdrop != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (defaultWindowInsetsPadding) {
                    Modifier
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                } else {
                    Modifier
                },
            )
            .offset { IntOffset(0, offsetYPx().roundToInt()) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
        ) {
            TabRowWithContour(
                tabs = tabs,
                selectedTabIndex = selectedTabIndex,
                onTabSelected = { index ->
                    if (interactive) onTabSelected(index)
                },
                onTabReselected = onTabReselected?.let { callback ->
                    { index -> if (interactive) callback(index) }
                },
                onTabClick = onTabClick?.let { callback ->
                    { index -> if (interactive) callback(index) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (tabTestTag != null) Modifier.testTag(tabTestTag) else Modifier),
                colors = if (glass) TabRowDefaults.tabRowColors() else TabRowDefaults.opaqueTabRowColors(),
                minWidth = TabRowDefaults.TabRowWithContourMinWidth,
                maxWidth = Dp.Infinity,
                height = TabRowDefaults.TabRowWithContourHeight,
                cornerRadius = TabRowDefaults.TabRowWithContourCornerRadius,
                contourPadding = TabRowDefaults.TabRowWithContourPadding,
                backdrop = activeBackdrop,
                commitOnRelease = commitOnRelease,
                dragSelectionEnabled = interactive,
                touchMotionEnabled = interactive,
                tabModifier = tabModifier,
                tabContent = tabContent,
            )
        }
        belowTabsContent()
    }
}
