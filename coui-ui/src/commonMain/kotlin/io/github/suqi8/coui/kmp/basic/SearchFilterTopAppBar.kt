// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.anim.COUIInEase
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.DelegatingBackdrop
import io.github.suqi8.coui.kmp.blur.InternalCouiBlurApi
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.acquireBackdropSampling
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.releaseBackdropSampling
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.effect.preferFastAnimatingFloatingSurfaces
import io.github.suqi8.coui.kmp.kit.effect.useSharedTopStripBackdropLayer
import io.github.suqi8.coui.kmp.kit.topappbar.CouiTopAppBarDefaults
import io.github.suqi8.coui.kmp.kit.topappbar.LocalCouiToolbarBackdrop
import io.github.suqi8.coui.kmp.kit.topappbar.LocalCouiToolbarSampleBlurRadius
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.ceil
import kotlin.math.round
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.layer.CompositingStrategy as LayerCompositingStrategy

/**
 * The Notes two-row bar specialised for a search page: the search field on the first row, the
 * filters for what is being searched on the second.
 *
 * This is the pattern, not another generic bar. It exists because the two rows must be stacked in a
 * particular order to look right, and the order is not what a caller would guess:
 *
 * 1. The material is recorded into its own [LayerBackdrop] first.
 * 2. Both rows are drawn *above* that node, outside the recording.
 * 3. The filter row — and anything glass-like inside the search row, through the provided
 *    [LocalBackdrop] — samples the recording, not the page.
 *
 * Skipping step 1 is the trap. If the chips sample the page directly, they see the raw list: a
 * black video cover passes under them at full contrast, while the bar two pixels away has already
 * been blurred and lifted by the 80% container colour. The chips then read darker than their own
 * surroundings, and the unselected wash — roughly 8% ColorDodge plus 8% Luminosity — is nowhere
 * near enough to hide it. Sampling the recording instead puts the chips on the same sheet the bar
 * is made of, which is what the Notes app does. Drawing the rows inside the recorded node is the
 * other trap: the chips would be recorded into the layer they sample, feeding themselves back.
 *
 * The search row's [LocalBackdrop] follows the material: while the bar is visible it is the
 * recording, so a search capsule's own glass samples the same sheet; while the bar is invisible
 * (a page that fades it in with [scrollFraction]) it is the page [backdrop] again, so a collapsed
 * search button is not left sampling a flat sheet that is not on screen.
 *
 * Compared with [TwoRowTopAppBar], which takes two arbitrary slots and paints both inside the
 * material, this component fixes the roles of the rows and owns the recording. Use it for a search
 * page; use [TwoRowTopAppBar] when the second row is not a filter strip.
 *
 * The reported height is the status bar plus the rows: [firstRowHeight], and when [filters] is
 * present, [rowGap] + [filterRowHeight] + [TwoRowTopAppBarDefaults.SecondRowBottom]. The material's
 * [extraHeight] fade band draws past that edge without taking layout space, exactly as
 * [AppBarBlurOverlay] does. Reserve the list's top inset with that same sum rather than measuring
 * the bar.
 *
 * @param filters The filter chips of the second row, or `null` for a bar with a search row only —
 *   a search page shows no filters until it has something to filter. An empty list is a filter row
 *   with no chips, not the same thing: the row's height still applies.
 * @param selectedFilter The index of the selected chip.
 * @param onFilterSelected Called with the index of a tapped chip.
 * @param modifier The modifier to be applied to the bar.
 * @param searchRow The search bar of the first row, centred in [firstRowHeight]. A
 *   [TopAppBarSearchBar] with `expanded = true` is the usual choice.
 * @param firstRowHeight The height of the search row below the status bar.
 * @param filterRowHeight The height of the filter row.
 * @param rowGap The room between the search row's bottom edge and the filter row.
 * @param leadingIcon An optional icon-only chip pinned before the filters — the sort menu of a
 *   search page. A popup it opens has to be hosted by the caller; this bar only reports the tap.
 * @param onLeadingIconClick Called when the leading chip is tapped.
 * @param filterContentPadding The padding inside the filter row, before the first chip and after
 *   the last.
 * @param containerColor The base colour of the material.
 * @param backdrop What the material samples — the page behind the bar. The filters never sample it
 *   directly; see the class-level note.
 * @param extraHeight How far the material reaches past the bar's bottom edge. Defaults to
 *   [TwoRowTopAppBarDefaults.ExtraHeight] (6dp) when [filters] is non-null — stopping 12dp below
 *   the chips so resting content below is untouched while scrolled items enter a smooth ramp — and
 *   to [AppBarBlurOverlayDefaults.ExtraHeight] (8dp) for the single-row state.
 * @param scrollFraction The material's overall alpha, read in the draw phase. A bar that is always
 *   visible returns `1f`.
 * @param platformRenderer Whether the platform's own backdrop blur may be used. Defaults to `false`
 *   because the bar records its own material: the platform effect samples the whole window and
 *   would feed the recording back into itself.
 * @param filtersAlpha Opacity producer for the second-row filter strip, read in the draw phase
 *   (e.g. `{ transitionState.filtersAlpha }`). Combined with automatic collapse fade-out when
 *   [searchRow] hosts a collapsing [TopAppBarSearchBar].
 */
private const val FILTER_COLLAPSE_FADE_MILLIS = 90
private val FILTER_COLLAPSE_TUCK_DISTANCE = 6.dp
private const val SEARCH_ROW_LIGHT_VEIL_MAX = 0.48f
private const val SEARCH_ROW_DARK_VEIL_MAX = 0.20f
private const val CHIP_ROW_LIGHT_VEIL_MAX = 0.67f
private const val CHIP_ROW_DARK_VEIL_MAX = 0.35f

@OptIn(InternalCouiBlurApi::class)
private class SearchRowVeiledBackdrop(
    override val upstreamBackdrop: Backdrop,
    private val pageColor: Color,
    private val veilColor: Color,
    private val veilMax: Float,
    private val scrollFraction: () -> Float,
) : DelegatingBackdrop {

    override val isCoordinatesDependent: Boolean
        get() = upstreamBackdrop.isCoordinatesDependent

    override val offsetResidualX: Float
        get() = upstreamBackdrop.offsetResidualX

    override val offsetResidualY: Float
        get() = upstreamBackdrop.offsetResidualY

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Int,
    ) {
        val margin = maxOf(size.width, size.height) * 2f + 256f
        val coverTopLeft = Offset(-margin, -margin)
        val coverSize = Size(size.width + margin * 2f, size.height + margin * 2f)
        drawRect(color = pageColor, topLeft = coverTopLeft, size = coverSize)
        with(upstreamBackdrop) {
            drawBackdrop(
                density = density,
                coordinates = coordinates,
                layerBlock = layerBlock,
                downscaleFactor = downscaleFactor,
            )
        }
        val veil = veilMax * scrollFraction().coerceIn(0f, 1f)
        if (veil > 0.001f) {
            drawRect(color = veilColor, topLeft = coverTopLeft, size = coverSize, alpha = veil)
        }
    }
}

/**
 * Captures the page region behind [SearchFilterTopAppBar] (`width × (barHeight + extraHeight)`)
 * into a single half-resolution offscreen [GraphicsLayer] once per frame on Android HWUI so that
 * [AppBarMaterialLayout] (`primaryLayer` + `sharpLayer`), [ChipTabGroup]'s shared row blur, and
 * [TopAppBarSearchBar]'s floating glass capsules all sample one cached GPU texture instead of
 * replaying the full-screen scrollable list's DisplayList 4–5 times per scroll frame.
 */
@OptIn(InternalCouiBlurApi::class)
@Stable
private class SharedTopStripBackdrop(
    override val upstreamBackdrop: Backdrop,
    private val stripLayer: GraphicsLayer,
    private val downscale: Int,
) : DelegatingBackdrop {

    override val isCoordinatesDependent: Boolean = true

    override var offsetResidualX: Float = 0f
        private set
    override var offsetResidualY: Float = 0f
        private set

    var stripCoordinates: LayoutCoordinates? = null
    private var hasRecordedStrip: Boolean = false

    fun recordStrip(
        drawScope: DrawScope,
        logicalWidth: Float,
        logicalHeight: Float,
    ) {
        val coords = stripCoordinates
        if (coords == null ||
            !coords.isAttached ||
            logicalWidth <= 0f ||
            logicalHeight <= 0f ||
            stripLayer.isReleased
        ) {
            hasRecordedStrip = false
            return
        }
        val ds = downscale.coerceAtLeast(1)
        val stripW = ceil(logicalWidth / ds).toInt().coerceAtLeast(1)
        val stripH = ceil(logicalHeight / ds).toInt().coerceAtLeast(1)
        val invDs = 1f / ds
        stripLayer.compositingStrategy = LayerCompositingStrategy.Offscreen
        stripLayer.setRectOutline(Offset.Zero, Size(stripW.toFloat(), stripH.toFloat()))
        stripLayer.clip = true
        stripLayer.record(
            density = drawScope,
            layoutDirection = drawScope.layoutDirection,
            size = IntSize(stripW, stripH),
        ) {
            scale(invDs, invDs, Offset.Zero) {
                with(upstreamBackdrop) {
                    drawBackdrop(
                        density = drawScope,
                        coordinates = coords,
                        layerBlock = null,
                        downscaleFactor = 1,
                    )
                }
            }
        }
        hasRecordedStrip = true
    }

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Int,
    ) {
        val stripCoords = stripCoordinates
        if (!hasRecordedStrip ||
            layerBlock != null ||
            coordinates == null ||
            !coordinates.isAttached ||
            stripCoords == null ||
            !stripCoords.isAttached ||
            stripLayer.isReleased
        ) {
            with(upstreamBackdrop) {
                drawBackdrop(density, coordinates, layerBlock, downscaleFactor)
            }
            offsetResidualX = upstreamBackdrop.offsetResidualX
            offsetResidualY = upstreamBackdrop.offsetResidualY
            return
        }

        val offset = try {
            stripCoords.localPositionOf(coordinates)
        } catch (_: Exception) {
            coordinates.positionInWindow() - stripCoords.positionInWindow()
        }
        val ds = downscale.coerceAtLeast(1).toFloat()
        withTransform({
            if (downscaleFactor > 1) {
                val inv = 1f / downscaleFactor
                val scaledX = offset.x * inv
                val scaledY = offset.y * inv
                val roundedX = round(scaledX * 0.5f).toInt().toFloat() * 2f
                val roundedY = round(scaledY * 0.5f).toInt().toFloat() * 2f
                offsetResidualX = (scaledX - roundedX) * downscaleFactor
                offsetResidualY = (scaledY - roundedY) * downscaleFactor
                translate(-roundedX, -roundedY)
                scale(ds * inv, ds * inv, Offset.Zero)
            } else {
                offsetResidualX = 0f
                offsetResidualY = 0f
                translate(-offset.x, -offset.y)
                scale(ds, ds, Offset.Zero)
            }
        }) {
            drawLayer(stripLayer)
        }
    }
}

/**
 * Coordinates an embedded [TopAppBarSearchBar] with its enclosing [SearchFilterTopAppBar] so the
 * second-row filter strip dissolves and collapses immediately when the search bar collapses,
 * instead of lingering over the underlying page while a host panel fades out.
 */
@Stable
internal class SearchFilterBarBridge {
    var bound by mutableStateOf(false)
    var expanded by mutableStateOf(true)
}

internal val LocalSearchFilterBarBridge = compositionLocalOf<SearchFilterBarBridge?> { null }

@Composable
fun SearchFilterTopAppBar(
    filters: List<ChipTabData>? = null,
    selectedFilter: Int = 0,
    onFilterSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    firstRowHeight: Dp = TwoRowTopAppBarDefaults.FirstRowHeight,
    filterRowHeight: Dp = TwoRowTopAppBarDefaults.SecondRowHeight,
    rowGap: Dp = TwoRowTopAppBarDefaults.SecondRowGap,
    leadingIcon: ImageVector? = null,
    onLeadingIconClick: () -> Unit = {},
    filterContentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
    extraHeight: Dp = if (filters != null) {
        TwoRowTopAppBarDefaults.ExtraHeight
    } else {
        AppBarBlurOverlayDefaults.ExtraHeight
    },
    scrollFraction: () -> Float = { 1f },
    platformRenderer: Boolean = false,
    filtersAlpha: () -> Float = { 1f },
    searchRow: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val filterBarBridge = remember { SearchFilterBarBridge() }
    val currentFiltersAlpha = rememberUpdatedState(filtersAlpha)
    val searchBarCollapsing = filterBarBridge.bound && !filterBarBridge.expanded
    val collapseFade = remember { Animatable(1f) }
    LaunchedEffect(filterBarBridge.bound, filterBarBridge.expanded) {
        if (!filterBarBridge.bound || filterBarBridge.expanded) {
            collapseFade.snapTo(1f)
        } else {
            collapseFade.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = FILTER_COLLAPSE_FADE_MILLIS, easing = COUIInEase),
            )
        }
    }
    val filtersMounted by remember(filters != null) {
        derivedStateOf {
            if (filters == null) {
                false
            } else if (!filterBarBridge.bound || filterBarBridge.expanded) {
                true
            } else {
                collapseFade.value > 0.001f
            }
        }
    }
    val statusBarTop = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    // Mirrors the rows below row for row, with this bar's own [rowGap] rather than
    // [TwoRowTopAppBarDefaults.barHeight]'s fixed SecondRowGap: a caller that moves the gap must
    // move the material with it, or the fade band stops short of the bar's bottom edge.
    val rowsHeight = firstRowHeight + if (filtersMounted) {
        rowGap + filterRowHeight + TwoRowTopAppBarDefaults.SecondRowBottom
    } else {
        0.dp
    }
    val barHeight = statusBarTop + rowsHeight
    val pageColor = COUITheme.colorScheme.background
    val isDark = pageColor.luminance() < 0.5f
    val blurEnabled = isBlurEnabled()
    val fastGlass = LocalTransitionFastGlass.current || (preferFastAnimatingFloatingSurfaces && searchBarCollapsing)
    val veilColor = if (isDark) Color.Black else containerColor
    val searchVeilMax = if (isDark) SEARCH_ROW_DARK_VEIL_MAX else SEARCH_ROW_LIGHT_VEIL_MAX
    val chipVeilMax = if (isDark) CHIP_ROW_DARK_VEIL_MAX else CHIP_ROW_LIGHT_VEIL_MAX
    val currentScrollFraction = rememberUpdatedState(scrollFraction)
    // Quantize the clamped scroll fraction inside derivedStateOf so once the list scrolls past
    // the 30dp ramp (99% of scrolling), downstream backdrop consumers do not invalidate and
    // rebuild RenderEffects on every scroll pixel.
    val quantizedScrollFraction by remember {
        derivedStateOf {
            val raw = currentScrollFraction.value().coerceIn(0f, 1f)
            (raw * 32f).roundToInt() / 32f
        }
    }
    val upstream = backdrop as? LayerBackdrop
    val useSharedTopStrip = useSharedTopStripBackdropLayer && blurEnabled && !fastGlass && backdrop != null
    val stripDownscale = if (density.density >= 2f) 2 else 1
    val sharedTopStrip = if (useSharedTopStrip) {
        val stripLayer = rememberGraphicsLayer()
        remember(backdrop, stripLayer, stripDownscale) {
            SharedTopStripBackdrop(
                upstreamBackdrop = backdrop,
                stripLayer = stripLayer,
                downscale = stripDownscale,
            )
        }
    } else {
        null
    }
    @OptIn(InternalCouiBlurApi::class)
    if (sharedTopStrip != null && backdrop != null) {
        DisposableEffect(backdrop) {
            backdrop.acquireBackdropSampling()
            onDispose { backdrop.releaseBackdropSampling() }
        }
    }
    val effectiveStripBackdrop = sharedTopStrip ?: backdrop
    // Zero-offscreen-layer backdrop decorator for the search row's CouiFloatingSurfaces capsules:
    // composites the live page + restrained veil (48% light / 20% dark) directly inside each
    // capsule's local patch recording without allocating an extra full-width LayerBackdrop pass.
    val searchRowVeiledBackdrop = if (effectiveStripBackdrop != null) {
        remember(effectiveStripBackdrop, pageColor, veilColor, searchVeilMax) {
            SearchRowVeiledBackdrop(
                upstreamBackdrop = effectiveStripBackdrop,
                pageColor = pageColor,
                veilColor = veilColor,
                veilMax = searchVeilMax,
                scrollFraction = { quantizedScrollFraction },
            )
        }
    } else {
        null
    }
    // Compatibility LayerBackdrop exposed via LocalBackdrop for custom searchRow callers that
    // expect a LayerBackdrop directly. Because TopAppBarSearchBar / SearchViewAnimate consume
    // LocalCouiToolbarBackdrop (backed by searchRowVeiledBackdrop), this layer remains idle
    // (hasConsumers == false) and records zero pixels during normal scrolling.
    var searchCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val searchRowLayerBackdrop = if (upstream != null) {
        rememberLayerBackdrop(upstream = upstream) {
            drawRect(pageColor)
            val coords = searchCoords
            if (coords != null && coords.isAttached) {
                with(upstream) {
                    drawBackdrop(
                        density = this@rememberLayerBackdrop,
                        coordinates = coords,
                        layerBlock = null,
                        downscaleFactor = 1,
                    )
                }
            }
            val veil = searchVeilMax * quantizedScrollFraction
            if (veil > 0f) drawRect(veilColor, alpha = veil)
        }
    } else {
        null
    }
    val searchRowBackdrop = searchRowLayerBackdrop ?: backdrop
    val chipBackdrop: Backdrop? = when {
        !blurEnabled || fastGlass || effectiveStripBackdrop == null -> null
        else -> effectiveStripBackdrop
    }
    val chipVeilProvider: (() -> Color) = remember(veilColor, chipVeilMax) {
        {
            val alpha = chipVeilMax * quantizedScrollFraction
            if (alpha > 0.001f) veilColor.copy(alpha = alpha) else Color.Transparent
        }
    }
    val materialRamp = if (filtersMounted) {
        twoRowAppBarMaterialRamp(
            statusBarTop = statusBarTop,
            firstRowHeight = firstRowHeight,
            rowGap = rowGap,
            totalHeight = barHeight + extraHeight,
        )
    } else {
        AppBarMaterialRamp()
    }
    val tuckDistancePx = with(density) { FILTER_COLLAPSE_TUCK_DISTANCE.toPx() }
    val extraHeightPx = with(density) { extraHeight.toPx() }
    val searchLayerHeight = statusBarTop + firstRowHeight + 16.dp
    CompositionLocalProvider(LocalEdgeToEdge provides true) {
        Layout(
            modifier = modifier
                .scrollToTopOnTap()
                .then(
                    if (sharedTopStrip != null) {
                        Modifier
                            .onGloballyPositioned { sharedTopStrip.stripCoordinates = it }
                            .drawWithContent {
                                sharedTopStrip.recordStrip(
                                    drawScope = this,
                                    logicalWidth = size.width,
                                    logicalHeight = size.height + extraHeightPx,
                                )
                                drawContent()
                            }
                    } else {
                        Modifier
                    },
                ),
            content = {
                AppBarMaterialLayout(
                    materialEnabled = true,
                    modifier = Modifier.fillMaxWidth().height(barHeight),
                    containerColor = containerColor,
                    backdrop = if (fastGlass) null else effectiveStripBackdrop,
                    extraHeight = extraHeight,
                    scrollFraction = scrollFraction,
                    platformRenderer = platformRenderer,
                    materialRamp = materialRamp,
                ) {}
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(searchLayerHeight)
                        .onGloballyPositioned { searchCoords = it }
                        .then(
                            if (blurEnabled && searchRowLayerBackdrop != null) {
                                Modifier.layerBackdrop(searchRowLayerBackdrop)
                            } else {
                                Modifier
                            },
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                        .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top)),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(firstRowHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        val searchCouiBackdrop = remember(searchRowVeiledBackdrop, density) {
                            searchRowVeiledBackdrop?.let { CouiBackdrop(it, density) }
                        }
                        searchCouiBackdrop?.RetainWhileComposed()
                        val toolbarBackdrop = searchCouiBackdrop ?: LocalCouiToolbarBackdrop.current
                        val sampleBlur = if (searchCouiBackdrop != null) {
                            with(density) { CouiTopAppBarDefaults.referenceBlurRadius.toPx() }
                        } else {
                            LocalCouiToolbarSampleBlurRadius.current
                        }
                        CompositionLocalProvider(
                            LocalBackdrop provides searchRowBackdrop,
                            LocalCouiToolbarBackdrop provides toolbarBackdrop,
                            LocalCouiToolbarSampleBlurRadius provides sampleBlur,
                            LocalSearchFilterBarBridge provides filterBarBridge,
                        ) {
                            searchRow()
                        }
                    }
                    if (filtersMounted && filters != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = rowGap,
                                    bottom = TwoRowTopAppBarDefaults.SecondRowBottom,
                                )
                                .height(filterRowHeight)
                                .graphicsLayer {
                                    val callerAlpha = currentFiltersAlpha.value().coerceIn(0f, 1f)
                                    val collapseAlpha = if (!filterBarBridge.bound || filterBarBridge.expanded) {
                                        1f
                                    } else {
                                        collapseFade.value.coerceIn(0f, 1f)
                                    }
                                    val combined = callerAlpha * collapseAlpha
                                    alpha = combined
                                    translationY = -tuckDistancePx * (1f - combined)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            // Sample the page backdrop directly with the bar's surface veil folded
                            // into the chips' blend pass (mathematically equivalent to blurring
                            // pre-veiled pixels, without replaying AppBarMaterialLayout's
                            // progressive blur on every scroll frame).
                            CompositionLocalProvider(
                                LocalChipTabBackdropVeil provides chipVeilProvider,
                            ) {
                                ChipTabGroup(
                                    tabs = filters,
                                    selectedIndex = selectedFilter,
                                    onSelectedChange = if (searchBarCollapsing) {
                                        {}
                                    } else {
                                        onFilterSelected
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    leadingIcon = leadingIcon,
                                    onLeadingIconClick = if (searchBarCollapsing) {
                                        {}
                                    } else {
                                        onLeadingIconClick
                                    },
                                    contentPadding = filterContentPadding,
                                    backdrop = chipBackdrop,
                                )
                            }
                        }
                    }
                }
            },
        ) { measurables, constraints ->
            // The material node is taller than the bar by the fade band, so it has to be measured
            // without the bar's height cap; the rows decide the size this component reports.
            val material = measurables[0].measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
            val searchLayer = measurables[1].measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
            val rows = measurables[2].measure(constraints.copy(minHeight = 0))
            layout(rows.width, rows.height) {
                material.placeRelative(0, 0)
                searchLayer.placeRelative(0, 0)
                rows.placeRelative(0, 0)
            }
        }
    }
}
