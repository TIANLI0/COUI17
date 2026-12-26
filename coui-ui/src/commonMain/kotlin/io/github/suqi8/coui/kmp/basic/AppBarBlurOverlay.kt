// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirst
import androidx.compose.ui.util.fastFirstOrNull
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.BackdropEffectScope
import io.github.suqi8.coui.kmp.blur.BlurDefaults
import io.github.suqi8.coui.kmp.blur.DelegatingBackdrop
import io.github.suqi8.coui.kmp.blur.InternalCouiBlurApi
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.LocalBackdrop
import io.github.suqi8.coui.kmp.blur.ProgressiveBlur
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.progressiveTextureBlur
import io.github.suqi8.coui.kmp.blur.rememberLayeredBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.topappbar.CouiTopAppBarDefaults
import io.github.suqi8.coui.kmp.kit.topappbar.LocalCouiToolbarBackdrop
import io.github.suqi8.coui.kmp.kit.topappbar.LocalCouiToolbarSampleBlurRadius
import io.github.suqi8.coui.kmp.squircle.LocalSquircleClippedHost
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.abs

/** Default values for [AppBarBlurOverlay]. */
object AppBarBlurOverlayDefaults {

    /**
     * How far the material reaches past the app bar's bottom edge.
     *
     * `AppBarBlurOverlayView.EXTRA_HEIGHT_DP_FIXED` (8dp). The behavior lays the overlay out to
     * `appBar.top .. appBar.bottom + extraHeightPx`
     * (`AppBarBlurOverlayBehavior.updateOverlayBounds`), so the material node is the bar plus this
     * band and `GradientBackgroundDrawable`'s ramp — anchored to the node's bottom edge — fades out
     * across the band instead of ending on the bar's own edge.
     *
     * A page with a taller band inflates its own overlay rather than taking this default: the
     * settings home uses `homepage_appbar_blur_extra_height` (14dp), Notes 16dp, File manager and
     * Clock 8dp. Each caller that wants one of those passes it explicitly through `extraHeight`;
     * the band must never be folded into the bar's own content height, because that also pushes the
     * list down by the same amount.
     *
     * The framework also declares `EXTRA_HEIGHT_DP_SCROLL_DRIVEN` (24dp) for an overlay whose alpha
     * is scroll driven, but no ColorOS 17 page uses it: measured on six system pages, the blur area
     * always ends a fixed 8, 14 or 16dp below the bar's visible bottom edge. Keeping 24dp as the
     * scroll-driven default stacked a second band on top of the caller's own.
     */
    val ExtraHeight = 8.dp

    /**
     * How far the material reaches past a two-row bar's bottom edge: 6dp.
     *
     * Together with `TwoRowTopAppBarDefaults.SecondRowBottom` (6dp), the material ends 12dp below
     * the chip row — sitting just above the first list item when scrolled to the top so resting
     * content stays completely sharp while scrolled items enter a smooth 39–44dp ramp.
     */
    val TwoRowExtraHeight = 6.dp

    /**
     * `AppBarBlurOverlayBehavior.ALPHA_SCROLL_THRESHOLD_DP`: the scroll distance over which the overlay's
     * alpha ramps from 0 to 1. At rest the overlay is invisible; it reaches full strength once the
     * content has scrolled this far.
     */
    val ScrollAlphaThresholdDp = 30f

    /**
     * The dark-theme page and blur-disabled fallback colour (black here; upstream `#303030`).
     *
     * Measured on ColorOS 17 gentle dark surfaces (`48 / 48 / 48`, matching Android's
     * `background_material_dark` → `material_grey_850`). Callers use [containerColor] both as the
     * dark page background and as the opaque solid fill when blur is disabled (`!isBlurEnabled()`).
     *
     * When blur is active in dark mode, ColorOS 17's top-bar gradient veil darkens scrolled content
     * with a black `0.4 -> 0.0` scrim rather than painting `#303030` over `#303030` (verified on
     * PKT110 ColorOS 17 Settings: a flat `#1A1A1A` card drops to `#101010` at `y = 0` and fades
     * linearly back to `#1A1A1A` at `barBottom + 8dp`, solving `0.4 * B + 0.6 * 26 = 16 -> B = 0`).
     * [AppBarMaterial] therefore remaps neutral dark container colours (including `#303030` and
     * `#1E1E1E`) to [Color.Black] for the gradient veil while preserving [DarkContainerColor] for
     * the blur-disabled opaque fallback.
     *
     * That measurement is ColorOS's softest dark style. Its default ("增强", and what the system's
     * own apps such as File Manager show) is a black page with cards 10 % white over it, so black
     * is used: on `#303030` pages the cards were `#454545` and code blocks read as holes.
     */
    val DarkContainerColor = Color(0xFF000000)

    /**
     * The material base colour for the current theme: the light theme's `surface`, which is
     * `coui_color_background_with_card` = `#f0f1f2` — the value the device's fully opaque top edge
     * holds — and [DarkContainerColor] for the dark theme.
     */
    @Composable
    fun containerColor(): Color {
        val scheme = COUITheme.colorScheme
        return if (scheme.background.luminance() < 0.5f) DarkContainerColor else scheme.surface
    }

    /**
     * The scroll-driven alpha the native overlay applies, `min(1, scrollPx / 30dp)`.
     *
     * Feed the result to [AppBarBlurOverlay]'s `scrollFraction`.
     *
     * @param scrollPx The distance the content has scrolled beneath the bar, in pixels.
     * @param density The density the threshold is converted with.
     */
    fun scrollAlpha(scrollPx: Float, density: Density): Float {
        val threshold = with(density) { ScrollAlphaThresholdDp.dp.toPx() }
        if (threshold <= 0f) return 1f
        return (scrollPx / threshold).coerceIn(0f, 1f)
    }

    /**
     * [scrollAlpha] with a resting floor, for a bar whose material never fades out completely.
     *
     * ColorOS 17's home page keeps a layer of material while the bar is fully expanded. The
     * downstream project measured `0.55` as that floor on a PLK110 running ColorOS 17, and feeds
     * this overload's result straight to [AppBarBlurOverlay]'s `scrollFraction`.
     *
     * Pass the content's actual displacement, **not** the bar's collapsed fraction. Binding the
     * alpha to the collapsed fraction makes it dip whenever the bar expands from an intermediate
     * position: the downstream project saw alpha fall from `1.0` to `0.55` when the list was
     * dragged down 240px from the middle and the avatar row came back, even though the material
     * had been fully opaque. Measured status-bar band luminance stayed at 222–225 (0–255) during
     * that drag against a 223–235 baseline, which is why the alpha has to follow displacement.
     *
     * @param scrollPx The distance the content has scrolled beneath the bar, in pixels.
     * @param density The density the threshold is converted with.
     * @param minAlpha The floor the result never drops below, coerced into `0f..1f`.
     */
    fun scrollAlpha(scrollPx: Float, density: Density, minAlpha: Float): Float {
        val floor = minAlpha.coerceIn(0f, 1f)
        return (floor + (1f - floor) * scrollAlpha(scrollPx, density)).coerceIn(0f, 1f)
    }

    /**
     * [scrollAlpha] with a scroll deadzone ([startOffset]) and custom fade-in [rampDistance].
     *
     * Multi-row bars ([TwoRowTopAppBar], [SearchFilterTopAppBar]) leave vertical breathing room
     * below their chip row before the first list card starts (`TwoRowTopAppBarDefaults.SecondRowBottom`
     * plus the list's own top gap). Starting the single-row 30dp ramp immediately at `scrollPx = 0`
     * drives the top veil to full strength before the first card even reaches the chips, which
     * reads as an abrupt dark flash in dark mode. Skipping that blank gap with [startOffset] and
     * widening [rampDistance] keeps the bar clean until content reaches the chips, then eases the
     * blur and gradient veil in smoothly.
     *
     * @param scrollPx The distance the content has scrolled from rest, in pixels.
     * @param density The density used to convert [startOffset] and [rampDistance] to pixels.
     * @param startOffset Scroll distance that stays at [minAlpha] before the fade-in begins.
     * @param rampDistance Scroll distance over which alpha eases from [minAlpha] to `1f`.
     * @param minAlpha Optional resting floor coerced into `0f..1f`.
     */
    fun scrollAlpha(
        scrollPx: Float,
        density: Density,
        startOffset: Dp,
        rampDistance: Dp = ScrollAlphaThresholdDp.dp,
        minAlpha: Float = 0f,
    ): Float {
        val floor = minAlpha.coerceIn(0f, 1f)
        val startPx = with(density) { startOffset.toPx() }
        val rampPx = with(density) { rampDistance.toPx() }
        val progress = if (rampPx <= 0f) {
            if (scrollPx > startPx) 1f else 0f
        } else {
            ((scrollPx - startPx) / rampPx).coerceIn(0f, 1f)
        }
        return (floor + (1f - floor) * progress).coerceIn(0f, 1f)
    }
}

/**
 * The ColorOS 17 app bar material overlay — `AppBarBlurOverlayView` as `AppBarBlurHelper` dresses
 * it.
 *
 * The native overlay is inflated at `layout_height=0dp` and resized by `AppBarBlurOverlayBehavior`
 * to the app bar's bounds plus [AppBarBlurOverlayDefaults.ExtraHeight], so the material is taller
 * than the bar. This composable measures its [content] to find the bar, draws the material over
 * `bar + extraHeight`, and reports the **bar's** height, so the extra band never reaches a
 * `Scaffold`'s content padding.
 *
 * The material keeps the framework's gradient shape, anchored to the node's bottom edge rather
 * than to the bar's: `GradientBackgroundDrawable` builds `LinearGradient(0, height, 0, 0, colors,
 * positions)`, which is alpha 0 on the bottom edge, 0.7 at 40% up, and 1 at the top (light theme),
 * or 0 up to 0.4 (dark theme). Because the node is `bar + extraHeight` tall, the bar's own bottom
 * edge still carries some surface colour and the colour fades to nothing over the extra band.
 *
 * The blur is a progressive one at the framework's 30px gradient radius, strongest at the node's
 * top edge and fading to sharp on its bottom edge. Stretching it over the extra band is what keeps
 * the bar's bottom edge visibly blurred — the same edge is almost sharp when the ramp is squeezed
 * into the bar alone — while the node's bottom edge is pixel-sharp, so the material meets the list
 * without a seam. The native blend curve (`pow(1 - t, gradientBlurSpeed)`) is applied by
 * [ProgressiveBlur].
 *
 * When [backdrop] is `null` — or the platform cannot run runtime shaders, which is everything below
 * Android 13 — the blur is skipped and the plain ramp is painted, the way the framework's gradient
 * lives in the app bar's own background drawable rather than in the RenderEffect.
 *
 * On ColorOS 17 (`OplusBuild` SDK 40 or later) [backdrop] is not used: the material is the platform
 * view `AppBarBlurHelper` dresses, with the framework's gradient-blur backdrop effect set once, and
 * scrolling only changes that view's alpha. ColorOS 16 exposes the same classes but composites the
 * effect over a black backdrop, which turns the whole bar dark, so it stays on COUI's engine along
 * with every other platform.
 *
 * @param modifier The modifier to be applied to the overlay. The reported size is the size of
 *   [content], coerced up to the incoming minimum constraints; the material is drawn [extraHeight]
 *   past the reported bottom edge.
 * @param containerColor The base colour the alpha ramp is drawn in. Defaults to
 *   [AppBarBlurOverlayDefaults.containerColor], which is the theme's `surface` in the light theme —
 *   `coui_color_background_with_card`, the value the device's fully opaque top edge holds — and
 *   [AppBarBlurOverlayDefaults.DarkContainerColor] in the dark theme.
 * @param backdrop The content to sample, normally [LocalBackdrop]'s value.
 * @param extraHeight How far the material reaches past the bar's bottom edge. Defaults to
 *   [AppBarBlurOverlayDefaults.ExtraHeight].
 * @param scrollFraction The scroll-driven alpha, `min(1, scrollPx / 30dp)` — see
 *   [AppBarBlurOverlayDefaults.scrollAlpha]. At `0` the overlay is invisible and draws nothing; the
 *   value is coerced into `0f..1f`.
 * @param content The app bar content. It is measured to find the bar's height, drawn on top of the
 *   material, and defines the layout height this composable reports.
 */
@Composable
fun AppBarBlurOverlay(
    modifier: Modifier = Modifier,
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
    extraHeight: Dp = AppBarBlurOverlayDefaults.ExtraHeight,
    scrollFraction: Float = 1f,
    platformRenderer: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    AppBarBlurOverlay(
        modifier = modifier,
        containerColor = containerColor,
        backdrop = backdrop,
        extraHeight = extraHeight,
        scrollFraction = { scrollFraction },
        platformRenderer = platformRenderer,
        content = content,
    )
}

/**
 * [AppBarBlurOverlay] whose alpha is read from a producer instead of a composed value.
 *
 * The producer is read in the draw phase, so a scroll-driven
 * [scrollFraction] does not recompose the bar on every frame. At rest it must return `0` (the
 * native overlay's `INVISIBLE` state); the material then draws nothing, leaving the content under
 * the bar sharp. A caller with no scroll state to observe should return `1f`.
 *
 * The `scrollFraction` overload with a [Float] forwards to this one.
 *
 * @param extraHeight How far the material reaches past the bar's bottom edge. Defaults to
 *   [AppBarBlurOverlayDefaults.ExtraHeight] (8dp). A page whose material band is taller — the
 *   settings home's `homepage_appbar_blur_extra_height` is 14dp — passes the value here instead of
 *   adding the band to its bar's content height, which would push the list down as well.
 * @param platformRenderer When the platform has its own backdrop blur (ColorOS, or Android 16), use
 *   it. It samples
 *   the window content, so a material whose **size changes every frame** — an app bar whose content
 *   height animates, for instance — feeds its own output back into the effect and the bar goes black
 *   for the duration of the animation. Prefer keeping the material a fixed size (fold the bar's
 *   content inside a bar that stays as tall as its expanded form); for a bar that cannot, pass
 *   `false` to use COUI's own engine, which samples the recorded [backdrop] layer instead.
 */
@Composable
fun AppBarBlurOverlay(
    scrollFraction: () -> Float,
    modifier: Modifier = Modifier,
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
    extraHeight: Dp = AppBarBlurOverlayDefaults.ExtraHeight,
    platformRenderer: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    // Same contract as the app bar material in [TopAppBar]: the blur needs content underneath the
    // bar. Outside a `Scaffold(edgeToEdge = true)` the caller has to provide [LocalEdgeToEdge]
    // itself, otherwise this degrades to a plain box around [content].
    val edgeToEdge = LocalEdgeToEdge.current
    AppBarMaterialLayout(
        materialEnabled = edgeToEdge,
        containerColor = containerColor,
        backdrop = backdrop,
        extraHeight = extraHeight,
        scrollFraction = scrollFraction,
        platformRenderer = platformRenderer,
        modifier = modifier,
        content = content,
    )
}

/**
 * When `true` (e.g. on an exiting iOS route sliding off-screen over a live blurred destination),
 * [AppBarMaterial] and [ChipTabGroup] paint their calibrated gradient / translucent surfaces
 * directly instead of executing multi-pass backdrop blur shaders, keeping dual-screen transitions
 * within the 120Hz frame budget without switching widget trees or flashing an opaque bar.
 */
val LocalTransitionFastGlass = compositionLocalOf { false }

/**
 * Whether an enclosing toolbar or app bar already applies a backdrop blur beneath its children.
 *
 * When `true` (or when [LocalToolbarBackdropBlurFraction] returns a positive value), nested glass
 * controls such as [HighlightedIconButton], [Button], [TabRowWithContour] and [InputField] scale
 * their own secondary blur radius down toward [TOOLBAR_NESTED_BLUR_SCALE] (`0.35f`) so two stacked
 * blurs do not compound into an overly soft halo, matching ColorOS 17 toolbar controls over
 * `AppBarBlurOverlay`.
 */
val LocalToolbarBackdropBlurred = compositionLocalOf { false }

/**
 * Scroll-driven blur alpha `[0f..1f]` of an enclosing [AppBarBlurOverlay] or
 * `TopAppBar(gradientGlass = true)`.
 */
val LocalToolbarBackdropBlurFraction = compositionLocalOf<() -> Float> { ZeroBlurFraction }

private val ZeroBlurFraction: () -> Float = { 0f }

internal const val TOOLBAR_NESTED_BLUR_SCALE = 0.35f

/**
 * Resolves the multiplier (`0.35f..1.0f`) nested toolbar glass controls apply to their blur radius.
 */
@Composable
internal fun rememberToolbarAttenuatedBlurScale(): () -> Float {
    val explicitBlurred = LocalToolbarBackdropBlurred.current
    val fractionProvider = LocalToolbarBackdropBlurFraction.current
    return remember(explicitBlurred, fractionProvider) {
        {
            if (explicitBlurred) {
                TOOLBAR_NESTED_BLUR_SCALE
            } else {
                val fraction = fractionProvider().coerceIn(0f, 1f)
                1f - (1f - TOOLBAR_NESTED_BLUR_SCALE) * fraction
            }
        }
    }
}

/**
 * The single measure policy behind [AppBarBlurOverlay] and the app bar scaffold in [TopAppBar].
 *
 * [content] is measured with its minimum constraints dropped, and the layout reports its size
 * coerced up to the incoming minimum constraints. When [materialEnabled] is set, the material is
 * measured to that size plus [extraHeight] and placed behind [content] at the top-left corner, so it
 * reaches [extraHeight] past the reported bottom edge. When it is not set, the material child is
 * omitted and the layout is a plain box around [content].
 *
 * [content] is invoked from exactly one place, and toggling [materialEnabled] only adds or removes
 * the material child, so the content subtree is not recreated.
 */
@Immutable
internal data class AppBarMaterialRamp(
    val blurStartFraction: Float = 0f,
    val blurCurve: Float = AppBarGlassDefaults.GradientBlurSpeed,
    val alphaMidFraction: Float = 0f,
)

/**
 * The validated material ramp for a two-row bar (search row + chip row) with a short
 * [TwoRowTopAppBarDefaults.ExtraHeight] (6dp) fade band:
 * - Blur holds full strength through the upper half of the chip row, then tapers from `5dp` below
 *   [rowGap] down to the material's bottom edge with `curve = 2.2f`, leaving visible blur along the
 *   chips' lower edge without spilling onto the first list item at rest.
 * - Surface tint holds 74% (light) / 38% (dark) down to the chip row's top edge, then eases gently
 *   across the remaining ~44dp so neither unselected chips over dark covers go black nor the lower
 *   edge forms a hard step.
 */
internal fun twoRowAppBarMaterialRamp(
    statusBarTop: Dp,
    firstRowHeight: Dp,
    rowGap: Dp,
    totalHeight: Dp,
): AppBarMaterialRamp {
    if (totalHeight <= 0.dp) return AppBarMaterialRamp()
    val secondRowTop = statusBarTop + firstRowHeight + rowGap
    return AppBarMaterialRamp(
        blurStartFraction = ((secondRowTop + 5.dp) / totalHeight).coerceIn(0f, 0.85f),
        blurCurve = TWO_ROW_BLUR_CURVE,
        alphaMidFraction = (secondRowTop / totalHeight).coerceIn(0.1f, 0.85f),
    )
}

private const val TWO_ROW_BLUR_CURVE = 2.2f
private const val FALLBACK_BUTTON_VEIL_TOP_LIGHT = 0.74f
private const val FALLBACK_BUTTON_VEIL_BOTTOM_LIGHT = 0.56f
private const val FALLBACK_BUTTON_VEIL_TOP_DARK = 0.36f
private const val FALLBACK_BUTTON_VEIL_BOTTOM_DARK = 0.24f

/**
 * Lightweight zero-double-blur [Backdrop] decorator that draws the enclosing app bar's translucent
 * gradient veil over [upstreamBackdrop] directly inside each child glass control's existing local
 * sampling pass (e.g. a 40dp [HighlightedIconButton] or [ToolbarTextButton]).
 *
 * By linearity of Gaussian blur, $\mathrm{Blur}(\alpha C + (1 - \alpha) I) = \alpha C + (1 - \alpha)\mathrm{Blur}(I)$,
 * so painting the bar's surface ramp inside the consumer's local recording matches sampling a
 * recorded [AppBarMaterial] without allocating a nested `LayerBackdrop` or running a second blur pass.
 *
 * Implements [DelegatingBackdrop] so [LayerBackdrop] consumer registration and readiness tracking
 * propagate transparently even when [AppBarMaterial] itself is idle or rendered by the platform view.
 */
@OptIn(InternalCouiBlurApi::class)
internal class AppBarVeiledBackdrop(
    override val upstreamBackdrop: Backdrop,
    private val veilColor: Color,
    private val isDarkTheme: Boolean,
    private val alphaMidFraction: Float,
    private val scrollFraction: () -> Float,
) : DelegatingBackdrop {

    internal var barCoordinates: LayoutCoordinates? = null
    internal var materialHeightPx: Int = 0

    override val isCoordinatesDependent: Boolean
        get() = upstreamBackdrop.isCoordinatesDependent

    override val offsetResidualX: Float
        get() = upstreamBackdrop.offsetResidualX

    override val offsetResidualY: Float
        get() = upstreamBackdrop.offsetResidualY

    private val colorStops: Array<Pair<Float, Color>> =
        appBarBlurOverlayColorStops(veilColor, isDarkTheme, alphaMidFraction)

    private val fallbackTopAlpha: Float =
        if (isDarkTheme) FALLBACK_BUTTON_VEIL_TOP_DARK else FALLBACK_BUTTON_VEIL_TOP_LIGHT
    private val fallbackBottomAlpha: Float =
        if (isDarkTheme) FALLBACK_BUTTON_VEIL_BOTTOM_DARK else FALLBACK_BUTTON_VEIL_BOTTOM_LIGHT

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Int,
    ) {
        with(upstreamBackdrop) {
            drawBackdrop(
                density = density,
                coordinates = coordinates,
                layerBlock = layerBlock,
                downscaleFactor = downscaleFactor,
            )
        }
        if (veilColor.alpha <= 0f) return
        val fraction = scrollFraction().coerceIn(0f, 1f)
        if (fraction <= 0.001f) return

        val inv = if (downscaleFactor > 1) 1f / downscaleFactor else 1f
        val barCoords = barCoordinates
        val matHeight = materialHeightPx
        val offsetInBarY = if (
            barCoords != null && barCoords.isAttached &&
            coordinates != null && coordinates.isAttached &&
            matHeight > 0
        ) {
            try {
                barCoords.localPositionOf(coordinates, Offset.Zero).y
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        // The backdrop node already allocates the blur kernel's padding. Keep only a small guard
        // for the translated patch origin. Scaling this with the downsampled pass avoids painting
        // a multi-screen rectangle for a bar that is only a few dozen pixels tall.
        val margin = 16f * downscaleFactor + 8f
        val coverTopLeft = Offset(-margin, -margin)
        val coverSize = Size(size.width + margin * 2f, size.height + margin * 2f)

        val brush = if (offsetInBarY != null) {
            val startY = -offsetInBarY * inv
            val endY = (matHeight.toFloat() - offsetInBarY) * inv
            if (endY > startY + 0.5f) {
                Brush.verticalGradient(
                    colorStops = colorStops,
                    startY = startY,
                    endY = endY,
                    tileMode = TileMode.Clamp,
                )
            } else {
                null
            }
        } else {
            val consumerHeight = ((density as? BackdropEffectScope)?.size?.height ?: size.height) * inv
            Brush.verticalGradient(
                colors = listOf(
                    veilColor.copy(alpha = veilColor.alpha * fallbackTopAlpha),
                    veilColor.copy(alpha = veilColor.alpha * fallbackBottomAlpha),
                ),
                startY = 0f,
                endY = consumerHeight.coerceAtLeast(1f),
                tileMode = TileMode.Clamp,
            )
        }
        if (brush != null) {
            drawRect(
                brush = brush,
                topLeft = coverTopLeft,
                size = coverSize,
                alpha = fraction,
            )
        }
    }
}

/**
 * Returns a lightweight [Backdrop] decorator that overlays the ColorOS 17 app bar's translucent
 * surface veil onto [backdrop] inside each consumer's existing local sampling pass, with zero extra
 * blur passes and zero nested offscreen layers.
 *
 * Bars built with [AppBarBlurOverlay], [SmallTopAppBar], [TopAppBar], [PinnedTopAppBar], and
 * [TwoRowTopAppBar] provide this automatically to their children. Use this helper for custom top
 * bars whose glass buttons sit as siblings outside [AppBarBlurOverlay].
 */
@Composable
fun rememberAppBarVeiledBackdrop(
    scrollFraction: () -> Float = { 1f },
    containerColor: Color = AppBarBlurOverlayDefaults.containerColor(),
    backdrop: Backdrop? = LocalBackdrop.current,
): Backdrop? {
    if (!isBlurEnabled() || backdrop == null) return null
    val isDarkTheme = COUITheme.colorScheme.background.luminance() < 0.5f
    val gradientColor = resolveAppBarGradientColor(containerColor, isDarkTheme)
    val currentFraction = rememberUpdatedState(scrollFraction)
    return remember(backdrop, gradientColor, isDarkTheme) {
        AppBarVeiledBackdrop(
            upstreamBackdrop = backdrop,
            veilColor = gradientColor,
            isDarkTheme = isDarkTheme,
            alphaMidFraction = 0f,
            scrollFraction = { currentFraction.value() },
        )
    }
}

/**
 * Optional external [LayerBackdrop] into which an enclosing [AppBarBlurOverlay] or
 * [TwoRowTopAppBar] records its rendered material layer in a single pass.
 *
 * Use this for split top bars whose glass controls (e.g. a top-layer title row, search button, or
 * fused segment tabs) sit as siblings outside [AppBarBlurOverlay] / [TwoRowTopAppBar]: wrap the
 * underlay in [ProvideAppBarMaterialRecorder], then pass
 * `rememberLayeredBackdrop(parent = pageBackdrop, overlay = recorder)` to the sibling controls.
 */
@Composable
fun ProvideAppBarMaterialRecorder(
    recorder: LayerBackdrop?,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAppBarMaterialRecorder provides recorder, content = content)
}

internal val LocalAppBarMaterialRecorder = compositionLocalOf<LayerBackdrop?> { null }

@OptIn(InternalCouiBlurApi::class)
@Composable
internal fun AppBarMaterialLayout(
    materialEnabled: Boolean,
    containerColor: Color,
    backdrop: Backdrop?,
    extraHeight: Dp,
    scrollFraction: () -> Float,
    modifier: Modifier = Modifier,
    platformRenderer: Boolean = true,
    materialRamp: AppBarMaterialRamp = AppBarMaterialRamp(),
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val blurEnabled = materialEnabled && isBlurEnabled()
    val fastGlass = LocalTransitionFastGlass.current
    val usePlatform = shouldUsePlatformAppBarMaterial(
        platformRenderer = platformRenderer,
        platformLocalEnabled = LocalPlatformAppBarMaterialEnabled.current,
        squircleClippedHost = LocalSquircleClippedHost.current,
        blurEnabled = blurEnabled,
        hasDefaultRamp = materialRamp == AppBarMaterialRamp(),
        hasBackdrop = backdrop != null,
    )
    val native = if (usePlatform && !fastGlass) rememberPlatformAppBarBackdropRenderer() else null
    val blurBackdrop = if (blurEnabled) backdrop else null
    val hasBlurSource = native != null || blurBackdrop != null
    val extraHeightPx = if (hasBlurSource) with(density) { extraHeight.roundToPx() } else 0
    val activeFraction = if (hasBlurSource) scrollFraction else ZeroBlurFraction
    val isDarkTheme = COUITheme.colorScheme.background.luminance() < 0.5f
    val gradientColor = resolveAppBarGradientColor(containerColor, isDarkTheme)
    val currentActiveFraction = rememberUpdatedState(activeFraction)
    val externalRecorder = LocalAppBarMaterialRecorder.current
    val recordMaterialVeil = !fastGlass && blurBackdrop != null &&
        externalRecorder != null
    val recordedMaterialLayer = if (recordMaterialVeil) externalRecorder else null
    val recordedBackdrop = if (recordedMaterialLayer != null && blurBackdrop != null) {
        rememberLayeredBackdrop(parent = blurBackdrop, overlay = recordedMaterialLayer)
    } else {
        null
    }

    // Without an external split-bar recorder, child glass controls paint the bar's aligned veil
    // directly inside their existing local sampling pass (zero extra LayerBackdrop or double blur).
    val veiledBackdrop = if (recordedBackdrop == null && blurBackdrop != null) {
        remember(blurBackdrop, gradientColor, isDarkTheme, materialRamp.alphaMidFraction) {
            AppBarVeiledBackdrop(
                upstreamBackdrop = blurBackdrop,
                veilColor = gradientColor,
                isDarkTheme = isDarkTheme,
                alphaMidFraction = materialRamp.alphaMidFraction,
                scrollFraction = { currentActiveFraction.value() },
            )
        }
    } else {
        null
    }
    val childBackdrop = recordedBackdrop ?: veiledBackdrop
    val childCouiBackdrop = remember(childBackdrop, density) {
        childBackdrop?.let { CouiBackdrop(it, density) }
    }
    val effectiveBackdrop = childBackdrop ?: LocalBackdrop.current
    val effectiveCouiToolbarBackdrop = childCouiBackdrop ?: LocalCouiToolbarBackdrop.current
    val effectiveSampleBlurRadius = if (childCouiBackdrop != null) {
        with(density) { CouiTopAppBarDefaults.referenceBlurRadius.toPx() }
    } else {
        LocalCouiToolbarSampleBlurRadius.current
    }
    Layout(
        content = {
            if (materialEnabled) {
                AppBarMaterial(
                    modifier = Modifier.layoutId("material"),
                    containerColor = containerColor,
                    backdrop = blurBackdrop,
                    scrollFraction = scrollFraction,
                    native = native,
                    materialRamp = materialRamp,
                    recordTo = recordedMaterialLayer,
                )
            }
            CompositionLocalProvider(
                LocalToolbarBackdropBlurFraction provides activeFraction,
                LocalBackdrop provides effectiveBackdrop,
                LocalCouiToolbarBackdrop provides effectiveCouiToolbarBackdrop,
                LocalCouiToolbarSampleBlurRadius provides effectiveSampleBlurRadius,
            ) {
                Box(Modifier.layoutId("content")) { content() }
            }
        },
        modifier = if (veiledBackdrop != null) {
            modifier.onGloballyPositioned { veiledBackdrop.barCoordinates = it }
        } else {
            modifier
        },
    ) { measurables, constraints ->
        val contentPlaceable =
            measurables
                .fastFirst { it.layoutId == "content" }
                .measure(constraints.copy(minWidth = 0, minHeight = 0))
        val width = maxOf(contentPlaceable.width, constraints.minWidth)
        val height = maxOf(contentPlaceable.height, constraints.minHeight)
        veiledBackdrop?.materialHeightPx = height + extraHeightPx
        val materialPlaceable =
            measurables
                .fastFirstOrNull { it.layoutId == "material" }
                ?.measure(
                    Constraints.fixed(
                        width = width,
                        height = height + extraHeightPx,
                    ),
                )
        layout(width, height) {
            materialPlaceable?.placeRelative(0, 0)
            contentPlaceable.placeRelative(0, 0)
        }
    }
}

/** Paints the progressive material when it has a source and a solid surface otherwise. */
@Composable
private fun AppBarMaterial(
    modifier: Modifier,
    containerColor: Color,
    backdrop: Backdrop?,
    scrollFraction: () -> Float,
    native: AppBarBackdropRenderer?,
    materialRamp: AppBarMaterialRamp,
    recordTo: LayerBackdrop?,
) {
    val density = LocalDensity.current
    val fastGlass = LocalTransitionFastGlass.current
    val isDarkTheme = COUITheme.colorScheme.background.luminance() < 0.5f
    val gradientColor = resolveAppBarGradientColor(containerColor, isDarkTheme)
    if (native != null && recordTo == null) {
        native.Material(
            containerColor = gradientColor,
            dark = isDarkTheme,
            alpha = scrollFraction,
            modifier = modifier.fillMaxSize(),
            alphaMidFraction = materialRamp.alphaMidFraction,
            paintRamp = true,
        )
        return
    }
    val brush = if (backdrop != null) {
        appBarBlurOverlayBrush(gradientColor, isDarkTheme, materialRamp.alphaMidFraction)
    } else {
        null
    }
    if (recordTo != null && backdrop != null && brush != null) {
        // LayerBackdrop samplers (both on Skiko, which replays SkPicture, and on Android HWUI,
        // where nested RenderEffect layers inside a recorded RenderNode force re-evaluation and
        // extra scratch RenderTargets per consumer) must never replay progressiveTextureBlur.
        // Draw the blur (platform native when available, Compose progressiveTextureBlur otherwise)
        // directly to screen and record only the lightweight gradient veil into recordTo so
        // sibling glass controls get the exact veil tint without recursive blur or double-painting.
        Box(modifier = modifier.fillMaxSize()) {
            if (native != null) {
                native.Material(
                    containerColor = gradientColor,
                    dark = isDarkTheme,
                    alpha = scrollFraction,
                    modifier = Modifier.fillMaxSize(),
                    alphaMidFraction = materialRamp.alphaMidFraction,
                    paintRamp = false,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            if (scrollFraction() > 0.001f) {
                                drawContent()
                            }
                        }
                        .graphicsLayer {
                            alpha = scrollFraction().coerceIn(0f, 1f)
                            compositingStrategy = CompositingStrategy.Auto
                        }
                        .progressiveTextureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = with(density) {
                                appBarEngineBlurRadiusPx(AppBarGlassDefaults.GradientBlurRadiusPx).toDp().value
                            },
                            gradient = ProgressiveBlur.Top.copy(
                                startFraction = materialRamp.blurStartFraction.coerceIn(0f, 0.95f),
                                endFraction = 1f,
                                curve = materialRamp.blurCurve,
                            ),
                            colors = BlurDefaults.blurColors(),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(recordTo)
                    .drawWithContent {
                        if (scrollFraction() > 0.001f) {
                            drawContent()
                        }
                    }
                    .graphicsLayer {
                        alpha = scrollFraction().coerceIn(0f, 1f)
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    }
                    .background(brush),
            )
        }
        return
    }
    val effect =
        if (backdrop == null) {
            Modifier.background(containerColor)
        } else if (fastGlass) {
            Modifier.background(requireNotNull(brush))
        } else {
            Modifier.progressiveTextureBlur(
                backdrop = backdrop,
                shape = RectangleShape,
                // `AppBarBlurParams.startBlurRadius` is an HWUI radius; the engine derives its sigma
                // as 0.45 x the radius it is given, so the platform's value is converted first.
                blurRadius = with(density) {
                    appBarEngineBlurRadiusPx(AppBarGlassDefaults.GradientBlurRadiusPx).toDp().value
                },
                gradient = ProgressiveBlur.Top.copy(
                    startFraction = materialRamp.blurStartFraction.coerceIn(0f, 0.95f),
                    endFraction = 1f,
                    curve = materialRamp.blurCurve,
                ),
                colors = BlurDefaults.blurColors(),
            ).background(requireNotNull(brush))
        }
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (recordTo != null) Modifier.layerBackdrop(recordTo) else Modifier)
            .drawWithContent {
                // Keep the blur node attached and its RenderEffects warm at scrollFraction == 0,
                // while skipping the offscreen progressive-blur draw work when completely invisible.
                // Evaluated before graphicsLayer so scrollFraction changes always invalidate an
                // enclosing LayerBackdrop recorder as well.
                if (scrollFraction() > 0.001f) {
                    drawContent()
                }
            }
            .graphicsLayer {
                alpha = scrollFraction().coerceIn(0f, 1f)
                // The alpha must be grouped, the way the native overlay's View.setAlpha is. The
                // blur draws through its own child layers, and a modulated alpha only scales this
                // node's direct draws, so it never reached them: any alpha above 0 painted the
                // material at full strength and the 30dp fade-in was a one-frame pop. The offscreen
                // buffer only exists while the material is translucent.
                compositingStrategy = CompositingStrategy.Auto
            }
            .then(effect),
    )
}

/**
 * Decides whether [AppBarMaterial] may host the platform's window-surface backdrop renderer
 * (`OplusViewBackgroundRenderEffect` on ColorOS 17) instead of COUI's Compose blur engine.
 *
 * The platform renderer is enabled on ColorOS 17+ for both default single-row bars and custom
 * two-row ramps (whose surface tint stops are forwarded to `GradientBackgroundDrawable`), and is
 * declined whenever:
 * - the caller passed `platformRenderer = false`,
 * - [LocalPlatformAppBarMaterialEnabled] is `false`,
 * - an enclosing host signaled [LocalSquircleClippedHost] (e.g. a corner-clipping `NavDisplay`), or
 * - blur is disabled.
 */
internal fun shouldUsePlatformAppBarMaterial(
    platformRenderer: Boolean,
    platformLocalEnabled: Boolean,
    squircleClippedHost: Boolean,
    blurEnabled: Boolean,
    hasDefaultRamp: Boolean = true,
    hasBackdrop: Boolean = true,
): Boolean = platformRenderer && platformLocalEnabled && !squircleClippedHost && blurEnabled

/**
 * Resolves the tint colour painted by [AppBarMaterial]'s gradient veil.
 *
 * In dark mode, neutral dark surface colours (such as `#303030` or `#1E1E1E`) would yield zero
 * darkening over a `#303030` page and actually lighten darker backgrounds when painted at
 * `0.4 -> 0.0` alpha. ColorOS 17 native dark bars and `TopAppBarSurface` use a black veil instead;
 * remapping achromatic dark container colours to [Color.Black] (preserving caller alpha) unifies
 * the dark shadow while keeping explicit chromatic tints and blur-disabled solid fills intact.
 */
internal fun resolveAppBarGradientColor(
    containerColor: Color,
    isDarkTheme: Boolean,
): Color {
    if (!isDarkTheme || containerColor.alpha <= 0f) return containerColor
    val isNeutralDark = containerColor.luminance() < 0.5f &&
        abs(containerColor.red - containerColor.green) < 0.01f &&
        abs(containerColor.green - containerColor.blue) < 0.01f
    return if (isNeutralDark) Color.Black.copy(alpha = containerColor.alpha) else containerColor
}

/**
 * The engine radius that reproduces an HWUI blur radius.
 *
 * HWUI's radius is not a sigma: `RenderEffect.createBlurEffect` — which
 * `OplusRenderEffect.createGradientBlurEffect` is built on — converts the radius it is given with
 * `SkBlurMask::ConvertRadiusToSigma`, a `0.57735` slope. COUI's engine takes a radius of its own and
 * derives the sigma with `0.45` ([TEXTURE_BLUR_SIGMA_SCALE]). Converting on the way in keeps the
 * engine's blur at the platform's strength, so the gradient silhouette matches the native one and the
 * downscale exponent (`downScaleExpFor`) stays on the level the platform's radius selects instead of
 * coarsening the sampling grid.
 */
private const val HWUI_BLUR_RADIUS_TO_SIGMA = 0.57735f

/** [hwuiRadiusPx] in pixels, as the radius COUI's engine takes for the same sigma. */
internal fun appBarEngineBlurRadiusPx(hwuiRadiusPx: Float): Float = hwuiRadiusPx * HWUI_BLUR_RADIUS_TO_SIGMA / TEXTURE_BLUR_SIGMA_SCALE

/**
 * The overlay's alpha ramp, stretched over the node's full height.
 *
 * `GradientBackgroundDrawable` builds `LinearGradient(0, height, 0, 0, colors, positions)` — the
 * ramp is measured from the **node's** bottom edge up. The node carries the bar plus the extra
 * band, so the bar's own bottom edge still has some alpha and the surface fades out below it.
 *
 * Compose's [Brush.verticalGradient] runs top→bottom while the native gradient runs bottom→top, so
 * the stops are mirrored — the same way the app bar's own gradient brush mirrors them. The
 * positions and alphas come from [AppBarGlassDefaults].
 */
internal fun appBarBlurOverlayColorStops(
    color: Color,
    dark: Boolean,
    alphaMidFraction: Float,
): Array<Pair<Float, Color>> {
    val mid = alphaMidFraction.coerceIn(0f, 0.95f)
    val baseAlpha = color.alpha
    return if (mid <= 0f) {
        if (dark) {
            arrayOf(
                0f to color.copy(alpha = baseAlpha * AppBarGlassDefaults.GradientAlphaDark),
                1f to color.copy(alpha = baseAlpha * AppBarGlassDefaults.GradientAlpha0),
            )
        } else {
            // `GradientBackgroundDrawable` does not interpolate its stops linearly: it fits a
            // monotone cubic (Fritsch-Carlson slopes) through them and bakes the curve into a
            // per-pixel ramp. Sampling that curve keeps the shoulder at 40% soft instead of the
            // two straight segments a three-stop LinearGradient draws.
            val curve = MonotoneAlphaCurve(
                floatArrayOf(AppBarGlassDefaults.GradientPos0, AppBarGlassDefaults.GradientPos1, AppBarGlassDefaults.GradientPos2),
                floatArrayOf(AppBarGlassDefaults.GradientAlpha0, AppBarGlassDefaults.GradientAlpha1, AppBarGlassDefaults.GradientAlpha2),
            )
            Array(GRADIENT_SAMPLES + 1) { i ->
                val y = i / GRADIENT_SAMPLES.toFloat()
                // Compose runs top -> bottom, the native ramp bottom -> top.
                y to color.copy(alpha = baseAlpha * curve.alphaAt(1f - y))
            }
        }
    } else {
        val tail = 1f - mid
        if (dark) {
            arrayOf(
                0f to color.copy(alpha = baseAlpha * AppBarGlassDefaults.GradientAlphaDark),
                mid to color.copy(alpha = baseAlpha * 0.38f),
                mid + tail * 0.25f to color.copy(alpha = baseAlpha * 0.32f),
                mid + tail * 0.50f to color.copy(alpha = baseAlpha * 0.22f),
                mid + tail * 0.75f to color.copy(alpha = baseAlpha * 0.10f),
                1f to color.copy(alpha = baseAlpha * AppBarGlassDefaults.GradientAlpha0),
            )
        } else {
            arrayOf(
                0f to color.copy(alpha = baseAlpha * AppBarGlassDefaults.GradientAlpha2),
                mid to color.copy(alpha = baseAlpha * 0.74f),
                mid + tail * 0.25f to color.copy(alpha = baseAlpha * 0.62f),
                mid + tail * 0.50f to color.copy(alpha = baseAlpha * 0.44f),
                mid + tail * 0.75f to color.copy(alpha = baseAlpha * 0.20f),
                1f to color.copy(alpha = baseAlpha * AppBarGlassDefaults.GradientAlpha0),
            )
        }
    }
}

@Composable
private fun appBarBlurOverlayBrush(
    color: Color,
    dark: Boolean,
    alphaMidFraction: Float,
): Brush = remember(color, dark, alphaMidFraction) {
    Brush.verticalGradient(*appBarBlurOverlayColorStops(color, dark, alphaMidFraction))
}

/** Samples of the light ramp's monotone curve: enough that no straight segment shows. */
private const val GRADIENT_SAMPLES = 24

/**
 * The alpha curve of `GradientBackgroundDrawable`: monotone cubic Hermite through ([positions],
 * [alphas]) (position 0 = the node's bottom edge, 1 = its top), with Fritsch-Butland interior
 * slopes and three-point endpoint slopes limited to keep the curve monotone, clamped to `0..1`.
 */
internal class MonotoneAlphaCurve(private val positions: FloatArray, private val alphas: FloatArray) {
    private val slopes: FloatArray = FloatArray(positions.size).also { m ->
        val n = positions.size
        if (n < 2) return@also
        val h = FloatArray(n - 1) { positions[it + 1] - positions[it] }
        val d = FloatArray(n - 1) { if (h[it] == 0f) 0f else (alphas[it + 1] - alphas[it]) / h[it] }
        if (n == 2) {
            m[0] = d[0]
            m[1] = d[0]
            return@also
        }
        for (k in 1 until n - 1) {
            m[k] = if (d[k - 1] * d[k] <= 0f) {
                0f
            } else {
                val w1 = 2f * h[k] + h[k - 1]
                val w2 = h[k] + 2f * h[k - 1]
                (w1 + w2) / (w1 / d[k - 1] + w2 / d[k])
            }
        }
        m[0] = endpointSlope(h[0], h[1], d[0], d[1])
        m[n - 1] = endpointSlope(h[n - 2], h[n - 3], d[n - 2], d[n - 3])
    }

    private fun endpointSlope(h0: Float, h1: Float, d0: Float, d1: Float): Float {
        val s = ((2f * h0 + h1) * d0 - h0 * d1) / (h0 + h1)
        return when {
            s * d0 <= 0f -> 0f
            d0 * d1 <= 0f && kotlin.math.abs(s) > kotlin.math.abs(3f * d0) -> 3f * d0
            else -> s
        }
    }

    fun alphaAt(position: Float): Float {
        val n = positions.size
        if (n == 0) return 0f
        if (position <= positions.first()) return alphas.first().coerceIn(0f, 1f)
        if (position >= positions.last()) return alphas.last().coerceIn(0f, 1f)
        var k = 1
        while (k < n - 1 && position > positions[k]) k++
        val h = positions[k] - positions[k - 1]
        if (h <= 0f) return alphas[k].coerceIn(0f, 1f)
        val t = (position - positions[k - 1]) / h
        val t2 = t * t
        val t3 = t2 * t
        val v = (2f * t3 - 3f * t2 + 1f) * alphas[k - 1] +
            (t3 - 2f * t2 + t) * h * slopes[k - 1] +
            (-2f * t3 + 3f * t2) * alphas[k] +
            (t3 - t2) * h * slopes[k]
        return v.coerceIn(0f, 1f)
    }
}

/**
 * Whether a top app bar's material follows the scroll (`AppBarBlurOverlayView`'s
 * `scrollDrivenAlphaEnabled = true`: invisible at rest, full after 30dp of content has scrolled
 * under the bar) or stays on (`false`, the framework's default and what most ColorOS 17 pages —
 * Gallery's timeline among them — inflate). Default `true`, the behaviour before this local.
 */
val LocalAppBarMaterialScrollDriven = compositionLocalOf { true }
