// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.utils

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer

internal actual val couiUsesNativeOffscreenLayerCache: Boolean = true

internal actual fun DrawScope.couiRasterizeLayerToImageBitmap(
    layer: GraphicsLayer,
    scale: Float,
): ImageBitmap? = null

internal actual fun DrawScope.couiCaptureBlurredBackdropTiers(
    sourceLayer: GraphicsLayer,
    maxBlurRadiusPx: Float,
    sourceBitmap: ImageBitmap?,
): BackdropBlurTiers? = null

internal actual fun couiWarmupTransitionSnapshotEngine(maxBlurRadiusPx: Float) = Unit
