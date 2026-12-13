// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.utils

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer

internal const val BACKDROP_LIGHT_PIVOT = 0.22f
internal const val BACKDROP_MID_PIVOT = 0.52f

internal class BackdropBlurTiers(
    val light: ImageBitmap,
    val mid: ImageBitmap,
    val heavy: ImageBitmap,
    val width: Int,
    val height: Int,
)

/**
 * True on platforms whose [GraphicsLayer] natively caches an offscreen GPU texture across frames
 * when `CompositingStrategy.Offscreen` is enabled (Android HWUI). On Skiko, `GraphicsLayer`
 * replays its recorded `SkPicture` on every `drawLayer`.
 */
internal expect val couiUsesNativeOffscreenLayerCache: Boolean

/**
 * Rasterizes [layer] once into an immutable [ImageBitmap] on platforms without native offscreen
 * [GraphicsLayer] texture caching, or returns `null` when native caching or Skia fallback applies.
 */
internal expect fun DrawScope.couiRasterizeLayerToImageBitmap(
    layer: GraphicsLayer,
    scale: Float = 1f,
): ImageBitmap?

/**
 * Captures [sourceLayer] once and generates three progressive native Gaussian blur tiers
 * ([BACKDROP_LIGHT_PIVOT], [BACKDROP_MID_PIVOT], and `1f`) on platforms with hardware GPU blur
 * shaders (Apple Metal Performance Shaders on Darwin), or returns `null` to use the fallback path.
 */
internal expect fun DrawScope.couiCaptureBlurredBackdropTiers(
    sourceLayer: GraphicsLayer,
    maxBlurRadiusPx: Float,
    sourceBitmap: ImageBitmap? = null,
): BackdropBlurTiers?

/** Asynchronously pre-compiles platform blur pipelines for [maxBlurRadiusPx]. */
internal expect fun couiWarmupTransitionSnapshotEngine(maxBlurRadiusPx: Float)
