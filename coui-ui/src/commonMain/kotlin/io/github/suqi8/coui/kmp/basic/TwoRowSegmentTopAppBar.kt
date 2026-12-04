// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * Compact first-row toolbar layout for [TwoRowTopAppBar] and [TwoRowSegmentTopAppBar]:
 * optional [navigationIcon], a 10dp gap ([TopAppBarDefaults.NavigationIconGap]), a single-line
 * title matching `TextAppearance.COUI.Toolbar.SecondTitle`, and trailing [actions].
 *
 * Unlike [SmallTopAppBar], this row does not apply status-bar insets itself, avoiding duplicate
 * top inset stacking inside [TwoRowTopAppBar] or custom edge-to-edge headers.
 *
 * @param title The toolbar title displayed in the row.
 * @param modifier The modifier applied to the row container.
 * @param height The fixed row height, [TwoRowTopAppBarDefaults.FirstRowHeight] (52dp) by default.
 * @param titleColor The target colour for [title], smoothly animated when contrast changes.
 * @param navigationIcon Optional leading navigation button.
 * @param actions Trailing action controls laid out with [TopAppBarDefaults.ActionMenuItemSpacing].
 */
@Composable
fun TwoRowTitleBarRow(
    title: String,
    modifier: Modifier = Modifier,
    height: Dp = TwoRowTopAppBarDefaults.FirstRowHeight,
    titleColor: Color = COUITheme.colorScheme.onSurface,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val animatedTitleColor by animateColorAsState(
        targetValue = titleColor,
        animationSpec = tween(durationMillis = 50),
        label = "twoRowTitleColor",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .padding(
                start = TopAppBarDefaults.NavigationIconPadding,
                end = TopAppBarDefaults.ActionIconPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null) {
            navigationIcon()
            Spacer(Modifier.width(TopAppBarDefaults.NavigationIconGap))
        }
        Text(
            text = title,
            color = animatedTitleColor,
            maxLines = 1,
            fontSize = with(LocalDensity.current) { TopAppBarDefaults.ToolbarTitleTextSize.toSp() },
            fontWeight = FontWeight(550),
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
            modifier = Modifier
                .weight(1f)
                .padding(end = TopAppBarDefaults.ActionIconGap),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                TopAppBarDefaults.ActionMenuItemSpacing,
                Alignment.End,
            ),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/**
 * ColorOS 17 two-row segmented top app bar ("Connect to PC" style): a compact title row
 * ([TwoRowTitleBarRow]) stacked above a full-width 40dp glass [TabRowWithContour] over one
 * continuous [TwoRowTopAppBar] material layer.
 *
 * The second row reads the veiled [LocalBackdrop] produced by [TwoRowTopAppBar] and automatically
 * switches [TabRowWithContour] between [TabRowDefaults.tabRowColors] and
 * [TabRowDefaults.opaqueTabRowColors] depending on [isBlurEnabled] and backdrop availability.
 *
 * @param title The first-row toolbar title.
 * @param tabs The segment labels shown in the second-row [TabRowWithContour].
 * @param selectedTabIndex The currently selected segment index.
 * @param onTabSelected Invoked when a segment becomes selected.
 * @param modifier The modifier applied to the underlying [TwoRowTopAppBar].
 * @param firstRowHeight The height of the first row below the status bar.
 * @param titleColor The target colour for [title].
 * @param navigationIcon Optional leading navigation button in the first row.
 * @param actions Trailing action buttons in the first row.
 * @param containerColor Base colour of the two-row bar material.
 * @param backdrop The page backdrop sampled by the material; pass `null` to disable glass blur.
 * @param scrollFraction Draw-phase material alpha producer (`0f..1f`).
 * @param platformRenderer Whether the platform backdrop renderer may be used. Pass `false` when
 *   sampling an app-recorded `LayerBackdrop`.
 * @param defaultWindowInsetsPadding Whether to apply horizontal display-cutout and navigation-bar
 *   insets inside [TwoRowTopAppBar].
 * @param dragSelectionEnabled Whether pressing and dragging across segments slides selection.
 * @param commitOnRelease Whether drag selection commits [onTabSelected] on release.
 * @param touchMotionEnabled Whether the segment capsule applies rubber-band touch deformation.
 * @param tabTestTag Optional semantics test tag applied to the [TabRowWithContour].
 * @param onTabReselected Optional callback when the active segment is tapped again.
 * @param onTabClick Optional callback when any segment is tapped without dragging.
 * @param tabModifier Optional modifier factory applied to each segment root node.
 * @param tabContent Optional custom composable slot for each segment.
 */
@Composable
fun TwoRowSegmentTopAppBar(
    title: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    firstRowHeight: Dp = TwoRowTopAppBarDefaults.FirstRowHeight,
    titleColor: Color = COUITheme.colorScheme.onSurface,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
    scrollFraction: () -> Float = { 1f },
    platformRenderer: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    dragSelectionEnabled: Boolean = true,
    commitOnRelease: Boolean = true,
    touchMotionEnabled: Boolean = true,
    tabTestTag: String? = null,
    onTabReselected: ((Int) -> Unit)? = null,
    onTabClick: ((Int) -> Unit)? = null,
    tabModifier: ((index: Int) -> Modifier)? = null,
    tabContent: (@Composable (index: Int, label: String, selected: Boolean) -> Unit)? = null,
) {
    CompositionLocalProvider(LocalEdgeToEdge provides true) {
        TwoRowTopAppBar(
            modifier = modifier,
            firstRowHeight = firstRowHeight,
            secondRowHeight = TwoRowTopAppBarDefaults.SegmentSecondRowHeight,
            containerColor = containerColor,
            backdrop = backdrop,
            scrollFraction = scrollFraction,
            platformRenderer = platformRenderer,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            secondRow = {
                val blurEnabled = isBlurEnabled()
                val activeBackdrop = if (blurEnabled && backdrop != null) LocalBackdrop.current else null
                val glass = activeBackdrop != null
                TabRowWithContour(
                    tabs = tabs,
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = onTabSelected,
                    onTabReselected = onTabReselected,
                    onTabClick = onTabClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TopAppBarDefaults.TitlePadding)
                        .then(if (tabTestTag != null) Modifier.testTag(tabTestTag) else Modifier),
                    colors = if (glass) TabRowDefaults.tabRowColors() else TabRowDefaults.opaqueTabRowColors(),
                    minWidth = TabRowDefaults.TabRowWithContourMinWidth,
                    maxWidth = Dp.Infinity,
                    height = TabRowDefaults.TabRowWithContourHeight,
                    cornerRadius = TabRowDefaults.TabRowWithContourCornerRadius,
                    contourPadding = TabRowDefaults.TabRowWithContourPadding,
                    backdrop = activeBackdrop,
                    dragSelectionEnabled = dragSelectionEnabled,
                    commitOnRelease = commitOnRelease,
                    touchMotionEnabled = touchMotionEnabled,
                    tabModifier = tabModifier,
                    tabContent = tabContent,
                )
            },
        ) {
            TwoRowTitleBarRow(
                title = title,
                height = firstRowHeight,
                titleColor = titleColor,
                navigationIcon = navigationIcon,
                actions = actions,
            )
        }
    }
}
