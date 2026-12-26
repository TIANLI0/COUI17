// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.kit.effect.createBackdropBlurRenderEffect
import io.github.suqi8.coui.kmp.kit.effect.createDirectBackdropBlurRenderEffect
import io.github.suqi8.coui.kmp.kit.effect.isKitRenderEffectSupported
import io.github.suqi8.coui.kmp.kit.effect.useDownscaledBackdropBlurLayer
import kotlin.math.roundToInt

/**
 * Default physics and visual parameters for ColorOS 17 card-to-fullscreen seamless container
 * expand/collapse transitions (`OplusViewSeamless` / `ViewSeamlessSpringImpl`).
 *
 * Unlike full-page horizontal swipe-back transitions (which darken the underlying page with a
 * `0.5f` black scrim and `1/4` horizontal parallax via [PredictiveBackMotionDefaults]), card
 * container transitions render without a local drop shadow around the expanding card and drive
 * the underlying list through an independent critically-damped backdrop spring channel:
 *
 * - **Blur-capable tier**: fullscreen clamped Gaussian blur (`0 -> 30.dp`), cool slate-navy
 *   ColorMix scrim (`#1C2634` up to `0.30f` alpha), and subtle inward zoom (`1.0f -> 0.90f`).
 *   Because the backdrop spring lags slightly on open (`320 / 1.0` vs main `420 / 1.12`) and
 *   decays cleanly on close (`240 / 1.0` vs main `200 / 0.86`), early open frames dim the list
 *   only subtly (~3%) while mid-collapse frames settle smoothly around ~7.5% before returning to
 *   full brightness.
 * - **Dim-only fallback tier** (when blur is disabled or unsupported): disables blur and inward
 *   scale and applies a `0.50f` black dim scrim over the underlying list.
 */
object CardExpandTransitionDefaults {
    // Main container geometry spring (phone / default rect)
    const val OPEN_STIFFNESS: Float = 420f
    const val OPEN_DAMPING_RATIO: Float = 1.12f
    const val CLOSE_STIFFNESS: Float = 200f
    const val CLOSE_DAMPING_RATIO: Float = 0.86f
    const val LARGE_SCREEN_OPEN_STIFFNESS: Float = 360f
    const val LARGE_SCREEN_CLOSE_STIFFNESS: Float = 180f
    const val CIRCLE_OPEN_STIFFNESS: Float = 360f
    const val CIRCLE_CLOSE_STIFFNESS: Float = 180f
    const val OPEN_VISIBILITY_THRESHOLD: Float = 0.002f
    const val CLOSE_VISIBILITY_THRESHOLD: Float = 0.0008f

    // Independent critically-damped backdrop sub-spring (blur + ColorMix scrim + inward scale)
    const val BACKDROP_OPEN_STIFFNESS: Float = 320f
    const val BACKDROP_OPEN_DAMPING_RATIO: Float = 1.0f
    const val BACKDROP_CLOSE_STIFFNESS: Float = 240f
    const val BACKDROP_CLOSE_DAMPING_RATIO: Float = 1.0f
    const val LARGE_SCREEN_BACKDROP_OPEN_STIFFNESS: Float = 260f
    const val LARGE_SCREEN_BACKDROP_CLOSE_STIFFNESS: Float = 220f

    // Backdrop visual parameters (A+ blur tier & A/B+ dim-only fallback)
    val BackdropBlurMaxRadius: Dp = 30.dp
    const val BACKDROP_BLUR_THRESHOLD_PX: Float = 0.5f
    val BackdropBlurScrimColor: Color = Color(0xFF1C2634)
    const val BACKDROP_BLUR_SCRIM_MAX_ALPHA: Float = 0.30f
    const val BACKDROP_MIN_SCALE: Float = 0.90f
    val BackdropFallbackScrimColor: Color = Color.Black
    const val BACKDROP_FALLBACK_DIM_MAX_ALPHA: Float = 0.50f
    const val BACKDROP_SCRIM_THRESHOLD_ALPHA: Float = 0.001f

    /** Expanding/collapsing cards render without a local drop shadow around their perimeter. */
    val CardShadowElevation: Dp = 0.dp

    // Source card snapshot crossfade & corner radius interpolation windows
    const val OPEN_MASK_FADE_START: Float = 0.10f
    const val OPEN_MASK_FADE_END: Float = 0.70f
    const val LARGE_SCREEN_OPEN_MASK_FADE_START: Float = 0.15f
    const val LARGE_SCREEN_OPEN_MASK_FADE_END: Float = 0.50f
    const val CLOSE_MASK_FADE_START: Float = 0.45f
    const val CLOSE_MASK_FADE_END: Float = 0.85f
    const val CORNER_BLEND_START: Float = 0.20f
    const val CORNER_BLEND_END: Float = 0.50f

    /** Default A+ backdrop style: blur + cool slate ColorMix scrim + inward scale, with dim-only fallback. */
    val DefaultBackdropStyle: CardExpandBackdropStyle = CardExpandBackdropStyle()

    /** Dim-only backdrop style matching the non-blur fallback tier (0.50f black scrim, no blur/scale). */
    val DimOnlyBackdropStyle: CardExpandBackdropStyle = CardExpandBackdropStyle(blurEnabled = false)

    /** Overdamped snappy spring for expanding a card container into a fullscreen destination. */
    fun openSpringSpec(largeScreen: Boolean = false): SpringSpec<Float> = spring(
        dampingRatio = OPEN_DAMPING_RATIO,
        stiffness = if (largeScreen) LARGE_SCREEN_OPEN_STIFFNESS else OPEN_STIFFNESS,
        visibilityThreshold = OPEN_VISIBILITY_THRESHOLD,
    )

    /** Slightly underdamped spring for collapsing a fullscreen destination back into its source card. */
    fun closeSpringSpec(largeScreen: Boolean = false): SpringSpec<Float> = spring(
        dampingRatio = CLOSE_DAMPING_RATIO,
        stiffness = if (largeScreen) LARGE_SCREEN_CLOSE_STIFFNESS else CLOSE_STIFFNESS,
        visibilityThreshold = CLOSE_VISIBILITY_THRESHOLD,
    )

    /** Critically-damped backdrop sub-spring for opening (blur/scrim/scale `0f -> 1f`). */
    fun backdropOpenSpringSpec(largeScreen: Boolean = false): SpringSpec<Float> = spring(
        dampingRatio = BACKDROP_OPEN_DAMPING_RATIO,
        stiffness = if (largeScreen) LARGE_SCREEN_BACKDROP_OPEN_STIFFNESS else BACKDROP_OPEN_STIFFNESS,
        visibilityThreshold = OPEN_VISIBILITY_THRESHOLD,
    )

    /** Critically-damped backdrop sub-spring for closing (blur/scrim/scale `1f -> 0f`). */
    fun backdropCloseSpringSpec(largeScreen: Boolean = false): SpringSpec<Float> = spring(
        dampingRatio = BACKDROP_CLOSE_DAMPING_RATIO,
        stiffness = if (largeScreen) LARGE_SCREEN_BACKDROP_CLOSE_STIFFNESS else BACKDROP_CLOSE_STIFFNESS,
        visibilityThreshold = CLOSE_VISIBILITY_THRESHOLD,
    )
}

/**
 * Visual configuration for the underlying list/page backdrop during a card-to-fullscreen expand
 * or collapse transition.
 *
 * When [blurEnabled] is `true`, [isPredictiveBackBlurSupported] is `true`, and [maxBlurRadius] is
 * positive, the backdrop renders the blur tier ([maxBlurRadius], [minScale], [blurScrimColor] at
 * [blurScrimMaxAlpha]). Otherwise it falls back cleanly to the dim-only tier (no blur, scale `1f`,
 * [fallbackScrimColor] at [fallbackScrimMaxAlpha]).
 */
@Immutable
data class CardExpandBackdropStyle(
    val blurEnabled: Boolean = true,
    val maxBlurRadius: Dp = CardExpandTransitionDefaults.BackdropBlurMaxRadius,
    val minScale: Float = CardExpandTransitionDefaults.BACKDROP_MIN_SCALE,
    val blurScrimColor: Color = CardExpandTransitionDefaults.BackdropBlurScrimColor,
    val blurScrimMaxAlpha: Float = CardExpandTransitionDefaults.BACKDROP_BLUR_SCRIM_MAX_ALPHA,
    val fallbackScrimColor: Color = CardExpandTransitionDefaults.BackdropFallbackScrimColor,
    val fallbackScrimMaxAlpha: Float = CardExpandTransitionDefaults.BACKDROP_FALLBACK_DIM_MAX_ALPHA,
)

/**
 * Computes the underlying backdrop blur radius (in pixels) for card-expand [progress] (`0f` = card
 * resting in list, `1f` = fullscreen page). Values at or below
 * [CardExpandTransitionDefaults.BACKDROP_BLUR_THRESHOLD_PX] collapse to `0f`.
 */
fun calculateCardExpandBackdropBlurRadiusPx(
    progress: Float,
    maxBlurRadiusPx: Float,
): Float {
    if (maxBlurRadiusPx <= 0f) return 0f
    val radius = maxBlurRadiusPx * progress.coerceIn(0f, 1f)
    return if (radius > CardExpandTransitionDefaults.BACKDROP_BLUR_THRESHOLD_PX) radius else 0f
}

/**
 * Computes the underlying backdrop inward scale factor for card-expand [progress] (`0f` -> `1f`,
 * `1f` -> [minScale]).
 */
fun calculateCardExpandBackdropScale(
    progress: Float,
    minScale: Float = CardExpandTransitionDefaults.BACKDROP_MIN_SCALE,
): Float {
    val clampedMin = minScale.coerceIn(0.5f, 1f)
    val clampedProgress = progress.coerceIn(0f, 1f)
    return 1f - (1f - clampedMin) * clampedProgress
}

/**
 * Computes the unified fullscreen backdrop scrim alpha for card-expand [progress] (`0f` = fully
 * clear, `1f` = maximally tinted at [maxAlpha]). Values at or below
 * [CardExpandTransitionDefaults.BACKDROP_SCRIM_THRESHOLD_ALPHA] collapse to `0f`.
 */
fun calculateCardExpandBackdropScrimAlpha(
    progress: Float,
    maxAlpha: Float = CardExpandTransitionDefaults.BACKDROP_BLUR_SCRIM_MAX_ALPHA,
): Float {
    val clampedMax = maxAlpha.coerceIn(0f, 1f)
    if (clampedMax <= 0f) return 0f
    val alpha = clampedMax * progress.coerceIn(0f, 1f)
    return if (alpha > CardExpandTransitionDefaults.BACKDROP_SCRIM_THRESHOLD_ALPHA) alpha else 0f
}

/**
 * Maps transition [progress] (`0f..1f`) into the `[0f..1f]` corner-radius interpolation factor
 * across `[startProgress, endProgress]` (default `[0.20f, 0.50f]`).
 */
fun calculateCardExpandCornerBlend(
    progress: Float,
    startProgress: Float = CardExpandTransitionDefaults.CORNER_BLEND_START,
    endProgress: Float = CardExpandTransitionDefaults.CORNER_BLEND_END,
): Float {
    if (progress <= startProgress) return 0f
    if (progress >= endProgress) return 1f
    val span = endProgress - startProgress
    if (span <= 0f) return 1f
    return ((progress - startProgress) / span).coerceIn(0f, 1f)
}

/**
 * Computes the source-card snapshot alpha from [openProgress] (`0f` = card resting in list,
 * `1f` = fullscreen page) for expanding (`exiting = false`) and collapsing (`exiting = true`)
 * transitions.
 *
 * - Expanding (`0f -> 1f`): stays `1f` until `0.10f` (`0.15f` on large screens), then fades to
 *   `0f` by `0.70f` (`0.50f` on large screens).
 * - Collapsing (`1f -> 0f`): stays `0f` while `openProgress > 0.55f` (close progress `< 0.45f`),
 *   then fades back to `1f` by `openProgress <= 0.15f` (close progress `>= 0.85f`).
 */
fun calculateCardExpandMaskAlpha(
    openProgress: Float,
    exiting: Boolean,
    largeScreen: Boolean = false,
): Float {
    val clampedOpen = openProgress.coerceIn(0f, 1f)
    return if (!exiting) {
        val start = if (largeScreen) {
            CardExpandTransitionDefaults.LARGE_SCREEN_OPEN_MASK_FADE_START
        } else {
            CardExpandTransitionDefaults.OPEN_MASK_FADE_START
        }
        val end = if (largeScreen) {
            CardExpandTransitionDefaults.LARGE_SCREEN_OPEN_MASK_FADE_END
        } else {
            CardExpandTransitionDefaults.OPEN_MASK_FADE_END
        }
        when {
            clampedOpen <= start -> 1f
            clampedOpen >= end -> 0f
            else -> (1f - (clampedOpen - start) / (end - start)).coerceIn(0f, 1f)
        }
    } else {
        val closeProgress = 1f - clampedOpen
        val start = CardExpandTransitionDefaults.CLOSE_MASK_FADE_START
        val end = CardExpandTransitionDefaults.CLOSE_MASK_FADE_END
        when {
            closeProgress <= start -> 0f
            closeProgress >= end -> 1f
            else -> ((closeProgress - start) / (end - start)).coerceIn(0f, 1f)
        }
    }
}

/**
 * Applies a clamped Gaussian blur [androidx.compose.ui.graphics.RenderEffect] optimized for
 * animating card-expand backdrops, or clears it at or below
 * [CardExpandTransitionDefaults.BACKDROP_BLUR_THRESHOLD_PX].
 */
fun GraphicsLayerScope.applyCardExpandBackdropBlur(radiusPx: Float) {
    renderEffect = if (isKitRenderEffectSupported() && radiusPx > CardExpandTransitionDefaults.BACKDROP_BLUR_THRESHOLD_PX) {
        createBackdropBlurRenderEffect(radiusPx)
    } else {
        null
    }
}

/**
 * Drives the independent ColorOS 17 backdrop sub-spring (`0f` = list at rest, `1f` = expanded
 * fullscreen destination) so the underlying list blur, ColorMix scrim, and inward scale follow
 * the critically-damped `320 / 1.0` (open) and `240 / 1.0` (close) curves.
 */
@Composable
fun rememberCardExpandBackdropProgress(
    expanded: Boolean,
    largeScreen: Boolean = false,
): State<Float> {
    val animatable = remember { Animatable(if (expanded) 1f else 0f) }
    LaunchedEffect(expanded, largeScreen) {
        val target = if (expanded) 1f else 0f
        if (animatable.value == target) return@LaunchedEffect
        val spec = if (expanded) {
            CardExpandTransitionDefaults.backdropOpenSpringSpec(largeScreen)
        } else {
            CardExpandTransitionDefaults.backdropCloseSpringSpec(largeScreen)
        }
        animatable.animateTo(targetValue = target, animationSpec = spec)
    }
    return animatable.asState()
}

/**
 * Applies the ColorOS 17 card-to-fullscreen underlying backdrop treatment to a list or host
 * container with zero per-frame recomposition.
 *
 * - Both [active] and [progress] (`0f` = list at rest, `1f` = fullscreen page) are read lazily in
 *   the draw and `graphicsLayer` phases.
 * - On blur-capable runtimes with [CardExpandBackdropStyle.blurEnabled], the container scales
 *   inward around its center (`1f -> minScale`) and blurs (`0 -> maxBlurRadius`), while a unified
 *   unscaled fullscreen ColorMix scrim (`blurScrimColor` up to `blurScrimMaxAlpha`) paints over
 *   the entire viewport so the scaled margins stay evenly dimmed.
 * - When blur is disabled or unsupported, blur and inward scale are omitted and the fallback
 *   scrim (`fallbackScrimColor` up to `fallbackScrimMaxAlpha`) is drawn instead.
 */
@Composable
fun Modifier.cardExpandBackdrop(
    active: () -> Boolean,
    progress: () -> Float,
    style: CardExpandBackdropStyle = CardExpandTransitionDefaults.DefaultBackdropStyle,
): Modifier {
    val density = LocalDensity.current
    val maxBlurRadiusPx = with(density) { style.maxBlurRadius.toPx() }
    val useBlurTier = style.blurEnabled && isPredictiveBackBlurSupported() && maxBlurRadiusPx > 0f
    val scrimColor = if (useBlurTier) style.blurScrimColor else style.fallbackScrimColor
    val scrimMaxAlpha = if (useBlurTier) style.blurScrimMaxAlpha else style.fallbackScrimMaxAlpha

    if (useBlurTier && useDownscaledBackdropBlurLayer) {
        return cardExpandDownscaledBackdrop(
            active = active,
            progress = progress,
            maxBlurRadiusPx = maxBlurRadiusPx,
            minScale = style.minScale,
            scrimColor = scrimColor,
            scrimMaxAlpha = scrimMaxAlpha,
        )
    }

    return this
        .drawWithContent {
            drawContent()
            if (!active()) return@drawWithContent
            val scrimAlpha = calculateCardExpandBackdropScrimAlpha(
                progress = progress(),
                maxAlpha = scrimMaxAlpha,
            )
            if (scrimAlpha > 0f) {
                drawRect(color = scrimColor, alpha = scrimColor.alpha * scrimAlpha)
            }
        }
        .graphicsLayer {
            transformOrigin = TransformOrigin.Center
            if (!active() || !useBlurTier) {
                scaleX = 1f
                scaleY = 1f
                return@graphicsLayer
            }
            val p = progress().coerceIn(0f, 1f)
            val scale = calculateCardExpandBackdropScale(
                progress = p,
                minScale = style.minScale,
            )
            scaleX = scale
            scaleY = scale
        }
        .graphicsLayer {
            if (!active() || !useBlurTier) {
                renderEffect = null
                return@graphicsLayer
            }
            val p = progress().coerceIn(0f, 1f)
            applyCardExpandBackdropBlur(
                calculateCardExpandBackdropBlurRadiusPx(
                    progress = p,
                    maxBlurRadiusPx = maxBlurRadiusPx,
                ),
            )
        }
}

internal fun calculateCardExpandBackdropDownscale(blurRadiusPx: Float): Float = when {
    blurRadiusPx >= 20f -> 0.25f
    blurRadiusPx >= 10f -> 0.5f
    else -> 1.0f
}

private class CardExpandMpsBackdropState {
    var tiers: BackdropBlurTiers? = null
    var sourceWidth: Int = 0
    var sourceHeight: Int = 0
    var maxBlurRadiusPx: Float = 0f

    fun clear() {
        tiers = null
        sourceWidth = 0
        sourceHeight = 0
        maxBlurRadiusPx = 0f
    }
}

private class CardExpandNativeBackdropState {
    var capturedWidth: Int = 0
    var capturedHeight: Int = 0
    var capturedMaxRadiusPx: Float = 0f
    var hasCaptured: Boolean = false

    fun clear() {
        capturedWidth = 0
        capturedHeight = 0
        capturedMaxRadiusPx = 0f
        hasCaptured = false
    }
}

/**
 * Offscreen backdrop blur path used on Android API 31+ and Skiko/Darwin:
 * - On Apple Darwin (iOS/macOS), captures the underlying content once into three hardware
 *   MetalPerformanceShaders Gaussian blur tiers (`0.22`, `0.52`, `1.0`) and crossfades between
 *   them per frame at 120fps without re-blurring on Skiko.
 * - On Android and other Skiko targets, renders into a 0.5x/0.25x offscreen `GraphicsLayer`.
 */
@Composable
internal fun Modifier.cardExpandDownscaledBackdrop(
    active: () -> Boolean,
    progress: () -> Float,
    maxBlurRadiusPx: Float,
    minScale: Float,
    scrimColor: Color,
    scrimMaxAlpha: Float,
): Modifier {
    val blurLayer = rememberGraphicsLayer()
    val mpsState = remember { CardExpandMpsBackdropState() }
    val nativeState = remember { CardExpandNativeBackdropState() }
    val sourceLayer = rememberGraphicsLayer()
    val midBlurLayer = rememberGraphicsLayer()
    val fullBlurLayer = rememberGraphicsLayer()
    val frozenHolder = LocalFrozenSnapshotHolder.current
    return drawWithContent {
        if (!active()) {
            mpsState.clear()
            nativeState.clear()
            if (!blurLayer.isReleased && blurLayer.renderEffect != null) {
                blurLayer.renderEffect = null
            }
            if (!sourceLayer.isReleased) {
                sourceLayer.alpha = 1f
                sourceLayer.compositingStrategy = CompositingStrategy.Auto
            }
            if (!midBlurLayer.isReleased) {
                midBlurLayer.alpha = 1f
                midBlurLayer.renderEffect = null
                midBlurLayer.compositingStrategy = CompositingStrategy.Auto
            }
            if (!fullBlurLayer.isReleased) {
                fullBlurLayer.alpha = 1f
                fullBlurLayer.renderEffect = null
                fullBlurLayer.compositingStrategy = CompositingStrategy.Auto
            }
            drawContent()
            return@drawWithContent
        }
        val p = progress().coerceIn(0f, 1f)
        val blurRadiusPx = calculateCardExpandBackdropBlurRadiusPx(
            progress = p,
            maxBlurRadiusPx = maxBlurRadiusPx,
        )
        val backdropScale = calculateCardExpandBackdropScale(
            progress = p,
            minScale = minScale,
        )

        if (couiUsesNativeOffscreenLayerCache) {
            val srcW = size.width.roundToInt().coerceAtLeast(1)
            val srcH = size.height.roundToInt().coerceAtLeast(1)
            val canCapture = !sourceLayer.isReleased &&
                !midBlurLayer.isReleased &&
                !fullBlurLayer.isReleased &&
                size.width >= 1f &&
                size.height >= 1f
            if (canCapture && blurRadiusPx > CardExpandTransitionDefaults.BACKDROP_BLUR_THRESHOLD_PX) {
                val needsCapture = !nativeState.hasCaptured ||
                    nativeState.capturedWidth != srcW ||
                    nativeState.capturedHeight != srcH ||
                    nativeState.capturedMaxRadiusPx != maxBlurRadiusPx
                if (needsCapture) {
                    val halfW = (srcW * 0.5f).roundToInt().coerceAtLeast(1)
                    val halfH = (srcH * 0.5f).roundToInt().coerceAtLeast(1)
                    val halfScaleX = halfW / srcW.toFloat()
                    val halfScaleY = halfH / srcH.toFloat()
                    sourceLayer.compositingStrategy = CompositingStrategy.Offscreen
                    sourceLayer.renderEffect = null
                    sourceLayer.setRectOutline(Offset.Zero, Size(srcW.toFloat(), srcH.toFloat()))
                    sourceLayer.clip = true
                    sourceLayer.record(size = IntSize(srcW, srcH)) {
                        this@drawWithContent.drawContent()
                    }

                    midBlurLayer.compositingStrategy = CompositingStrategy.Offscreen
                    midBlurLayer.clip = true
                    midBlurLayer.setRectOutline(Offset.Zero, Size(halfW.toFloat(), halfH.toFloat()))
                    midBlurLayer.renderEffect = createDirectBackdropBlurRenderEffect(maxBlurRadiusPx * 0.40f * 0.5f)
                    midBlurLayer.record(size = IntSize(halfW, halfH)) {
                        withTransform({ scale(halfScaleX, halfScaleY, Offset.Zero) }) {
                            drawLayer(sourceLayer)
                        }
                    }

                    fullBlurLayer.compositingStrategy = CompositingStrategy.Offscreen
                    fullBlurLayer.clip = true
                    fullBlurLayer.setRectOutline(Offset.Zero, Size(halfW.toFloat(), halfH.toFloat()))
                    fullBlurLayer.renderEffect = createDirectBackdropBlurRenderEffect(maxBlurRadiusPx * 0.5f)
                    fullBlurLayer.record(size = IntSize(halfW, halfH)) {
                        withTransform({ scale(halfScaleX, halfScaleY, Offset.Zero) }) {
                            drawLayer(sourceLayer)
                        }
                    }
                    sourceLayer.alpha = 1f
                    nativeState.capturedWidth = srcW
                    nativeState.capturedHeight = srcH
                    nativeState.capturedMaxRadiusPx = maxBlurRadiusPx
                    nativeState.hasCaptured = true
                }
            }

            withTransform({
                if (backdropScale != 1f) scale(backdropScale, backdropScale, center)
            }) {
                if (!nativeState.hasCaptured) {
                    this@drawWithContent.drawContent()
                } else {
                    val halfW = nativeState.capturedWidth / 2f
                    val halfH = nativeState.capturedHeight / 2f
                    val upscaleX = nativeState.capturedWidth / halfW
                    val upscaleY = nativeState.capturedHeight / halfH
                    if (p <= BACKDROP_LIGHT_PIVOT) {
                        sourceLayer.alpha = 1f
                        drawLayer(sourceLayer)
                        val t = (p / BACKDROP_LIGHT_PIVOT).coerceIn(0f, 1f)
                        midBlurLayer.alpha = t
                        if (t > 0.005f) {
                            withTransform({ scale(upscaleX, upscaleY, Offset.Zero) }) {
                                drawLayer(midBlurLayer)
                            }
                        }
                    } else {
                        midBlurLayer.alpha = 1f
                        withTransform({ scale(upscaleX, upscaleY, Offset.Zero) }) {
                            drawLayer(midBlurLayer)
                        }
                        val t = ((p - BACKDROP_LIGHT_PIVOT) / (1f - BACKDROP_LIGHT_PIVOT)).coerceIn(0f, 1f)
                        fullBlurLayer.alpha = t
                        if (t > 0.005f) {
                            withTransform({ scale(upscaleX, upscaleY, Offset.Zero) }) {
                                drawLayer(fullBlurLayer)
                            }
                        }
                    }
                }
            }

            val scrimAlpha = calculateCardExpandBackdropScrimAlpha(
                progress = p,
                maxAlpha = scrimMaxAlpha,
            )
            if (scrimAlpha > 0f) {
                drawRect(color = scrimColor, alpha = scrimColor.alpha * scrimAlpha)
            }
            return@drawWithContent
        }

        val canRecordDownscaled = blurRadiusPx > CardExpandTransitionDefaults.BACKDROP_BLUR_THRESHOLD_PX &&
            !blurLayer.isReleased &&
            size.width >= 1f &&
            size.height >= 1f

        var drewMpsTiers = false
        if (canRecordDownscaled && !couiUsesNativeOffscreenLayerCache) {
            val srcW = size.width.roundToInt().coerceAtLeast(1)
            val srcH = size.height.roundToInt().coerceAtLeast(1)
            val needsCapture = mpsState.tiers == null ||
                mpsState.sourceWidth != srcW ||
                mpsState.sourceHeight != srcH ||
                mpsState.maxBlurRadiusPx != maxBlurRadiusPx
            if (needsCapture) {
                if (blurLayer.renderEffect != null) {
                    blurLayer.renderEffect = null
                }
                blurLayer.setRectOutline(Offset.Zero, Size(srcW.toFloat(), srcH.toFloat()))
                blurLayer.clip = true
                blurLayer.record(size = IntSize(srcW, srcH)) {
                    this@drawWithContent.drawContent()
                }
                val captured = couiCaptureBlurredBackdropTiers(
                    sourceLayer = blurLayer,
                    maxBlurRadiusPx = maxBlurRadiusPx,
                    sourceBitmap = frozenHolder?.bitmap,
                )
                if (captured != null) {
                    mpsState.tiers = captured
                    mpsState.sourceWidth = srcW
                    mpsState.sourceHeight = srcH
                    mpsState.maxBlurRadiusPx = maxBlurRadiusPx
                } else {
                    mpsState.clear()
                }
            }
            val tiers = mpsState.tiers
            if (tiers != null) {
                val dstSize = IntSize(srcW, srcH)
                withTransform({
                    if (backdropScale != 1f) {
                        scale(scaleX = backdropScale, scaleY = backdropScale, pivot = center)
                    }
                }) {
                    when {
                        p < BACKDROP_LIGHT_PIVOT -> {
                            this@drawWithContent.drawContent()
                            val lightAlpha = (p / BACKDROP_LIGHT_PIVOT).coerceIn(0f, 1f)
                            if (lightAlpha > 0.005f) {
                                drawImage(
                                    image = tiers.light,
                                    dstOffset = IntOffset.Zero,
                                    dstSize = dstSize,
                                    alpha = lightAlpha,
                                )
                            }
                        }

                        p < BACKDROP_MID_PIVOT -> {
                            val midAlpha =
                                ((p - BACKDROP_LIGHT_PIVOT) / (BACKDROP_MID_PIVOT - BACKDROP_LIGHT_PIVOT))
                                    .coerceIn(0f, 1f)
                            if (midAlpha < 0.99f) {
                                drawImage(
                                    image = tiers.light,
                                    dstOffset = IntOffset.Zero,
                                    dstSize = dstSize,
                                    alpha = 1f,
                                )
                            }
                            if (midAlpha > 0.005f) {
                                drawImage(
                                    image = tiers.mid,
                                    dstOffset = IntOffset.Zero,
                                    dstSize = dstSize,
                                    alpha = midAlpha,
                                )
                            }
                        }

                        else -> {
                            val heavyAlpha =
                                ((p - BACKDROP_MID_PIVOT) / (1f - BACKDROP_MID_PIVOT)).coerceIn(0f, 1f)
                            if (heavyAlpha < 0.99f) {
                                drawImage(
                                    image = tiers.mid,
                                    dstOffset = IntOffset.Zero,
                                    dstSize = dstSize,
                                    alpha = 1f,
                                )
                            }
                            if (heavyAlpha > 0.005f) {
                                drawImage(
                                    image = tiers.heavy,
                                    dstOffset = IntOffset.Zero,
                                    dstSize = dstSize,
                                    alpha = heavyAlpha,
                                )
                            }
                        }
                    }
                }
                drewMpsTiers = true
            }
        }

        if (!drewMpsTiers && canRecordDownscaled) {
            val downscale = calculateCardExpandBackdropDownscale(blurRadiusPx)
            val scaledW = (size.width * downscale).roundToInt().coerceAtLeast(1)
            val scaledH = (size.height * downscale).roundToInt().coerceAtLeast(1)
            val sx = scaledW / size.width
            val sy = scaledH / size.height
            val targetEffect = createDirectBackdropBlurRenderEffect(blurRadiusPx * ((sx + sy) * 0.5f))
            blurLayer.setRectOutline(Offset.Zero, Size(scaledW.toFloat(), scaledH.toFloat()))
            blurLayer.clip = true
            if (blurLayer.renderEffect != targetEffect) {
                blurLayer.renderEffect = targetEffect
            }
            blurLayer.record(size = IntSize(scaledW, scaledH)) {
                withTransform({
                    if (backdropScale != 1f) {
                        scale(
                            scaleX = backdropScale,
                            scaleY = backdropScale,
                            pivot = Offset(scaledW * 0.5f, scaledH * 0.5f),
                        )
                    }
                    scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero)
                }) {
                    this@drawWithContent.drawContent()
                }
            }
            val invScaleX = size.width / scaledW
            val invScaleY = size.height / scaledH
            withTransform({
                scale(scaleX = invScaleX, scaleY = invScaleY, pivot = Offset.Zero)
            }) {
                drawLayer(blurLayer)
            }
        } else if (!drewMpsTiers) {
            if (!blurLayer.isReleased && blurLayer.renderEffect != null) {
                blurLayer.renderEffect = null
            }
            if (backdropScale != 1f) {
                withTransform({
                    scale(scaleX = backdropScale, scaleY = backdropScale, pivot = center)
                }) {
                    this@drawWithContent.drawContent()
                }
            } else {
                drawContent()
            }
        }

        val scrimAlpha = calculateCardExpandBackdropScrimAlpha(
            progress = p,
            maxAlpha = scrimMaxAlpha,
        )
        if (scrimAlpha > 0f) {
            drawRect(color = scrimColor, alpha = scrimColor.alpha * scrimAlpha)
        }
    }
}
