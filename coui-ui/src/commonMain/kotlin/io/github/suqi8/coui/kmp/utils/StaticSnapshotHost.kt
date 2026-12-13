// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

internal class FrozenSnapshotHolder {
    var bitmap: ImageBitmap? = null
}

internal val LocalFrozenSnapshotHolder = staticCompositionLocalOf<FrozenSnapshotHolder?> { null }

/**
 * Freezes [content] into a single static offscreen snapshot while [frozen] is `true`, avoiding
 * repeated per-frame layout/blur replays during page transitions or idle dual-pane scrolling.
 *
 * - On Android HWUI, enables `CompositingStrategy.Offscreen` on a recorded [androidx.compose.ui.graphics.layer.GraphicsLayer]
 *   so HWUI reuses the cached GPU texture directly.
 * - On Apple Darwin (iOS/macOS), rasterizes the recorded layer once via Metal into an immutable
 *   [ImageBitmap] and blits it directly on subsequent frames, eliminating Skiko `SkPicture` replay.
 *
 * @param frozen Whether [content] should currently be frozen into a static snapshot.
 * @param modifier Modifier applied to the snapshot host container.
 * @param collapseLayoutWhenFrozen When `true`, collapses the inner child layout to `0×0` once the
 *   snapshot is captured so touch/scroll input passes straight through to underlying layers (useful
 *   for interruptible exit animations).
 * @param onSnapshotCapturedChanged Optional callback invoked when the captured state toggles.
 * @param content The composable subtree to host and optionally freeze.
 */
@Composable
fun StaticSnapshotHost(
    frozen: Boolean,
    modifier: Modifier = Modifier,
    collapseLayoutWhenFrozen: Boolean = false,
    onSnapshotCapturedChanged: ((Boolean) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val snapshotLayer = rememberGraphicsLayer()
    val recordedRef = remember { BooleanArray(1) }
    val recordedSizeRef = remember { IntArray(2) }
    val rasterRef = remember { arrayOfNulls<ImageBitmap>(1) }
    var snapshotCaptured by remember { mutableStateOf(false) }
    val holder = LocalFrozenSnapshotHolder.current

    if (!frozen) {
        recordedRef[0] = false
        recordedSizeRef[0] = 0
        recordedSizeRef[1] = 0
        rasterRef[0] = null
        holder?.bitmap = null
        if (snapshotCaptured) {
            snapshotCaptured = false
        }
        if (!snapshotLayer.isReleased && snapshotLayer.compositingStrategy != CompositingStrategy.Auto) {
            snapshotLayer.compositingStrategy = CompositingStrategy.Auto
        }
    }

    val isContentCollapsed = frozen && collapseLayoutWhenFrozen && snapshotCaptured
    SideEffect {
        onSnapshotCapturedChanged?.invoke(isContentCollapsed)
    }

    Box(
        modifier.then(
            if (frozen) {
                Modifier.drawWithContent {
                    val w = size.width.toInt()
                    val h = size.height.toInt()
                    val targetStrategy = if (couiUsesNativeOffscreenLayerCache) {
                        CompositingStrategy.Offscreen
                    } else {
                        CompositingStrategy.Auto
                    }
                    if (!snapshotLayer.isReleased && snapshotLayer.compositingStrategy != targetStrategy) {
                        snapshotLayer.compositingStrategy = targetStrategy
                    }
                    if (!recordedRef[0] || recordedSizeRef[0] != w || recordedSizeRef[1] != h) {
                        snapshotLayer.record { this@drawWithContent.drawContent() }
                        val captured = if (couiUsesNativeOffscreenLayerCache) {
                            null
                        } else {
                            couiRasterizeLayerToImageBitmap(snapshotLayer, scale = 1f)
                        }
                        rasterRef[0] = captured
                        holder?.bitmap = captured
                        recordedRef[0] = true
                        recordedSizeRef[0] = w
                        recordedSizeRef[1] = h
                        if (!snapshotCaptured) {
                            snapshotCaptured = true
                        }
                    }
                    val bmp = rasterRef[0]
                    if (bmp != null && w > 0 && h > 0) {
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(w, h),
                        )
                    } else if (!snapshotLayer.isReleased) {
                        if (!couiUsesNativeOffscreenLayerCache &&
                            snapshotLayer.compositingStrategy != CompositingStrategy.Offscreen
                        ) {
                            snapshotLayer.compositingStrategy = CompositingStrategy.Offscreen
                        }
                        drawLayer(snapshotLayer)
                    }
                }
            } else {
                Modifier
            },
        ),
    ) {
        Box(
            Modifier.layout { measurable, constraints ->
                if (isContentCollapsed) {
                    layout(0, 0) {}
                } else {
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        placeable.place(0, 0)
                    }
                }
            },
        ) {
            content()
        }
    }
}
