// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.blur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density

/**
 * A [Backdrop] that composites a recorded [overlay] [LayerBackdrop] (for example, a top app bar's
 * blurred & gradient-veiled material layer) directly over [parent] (the underlying page backdrop).
 *
 * Mirrors COUI-Kit's `rememberCouiBackdrop(parent = backdrop)` chaining:
 * - [overlay] records only the top bar's own material in a single pass (zero duplicate blur),
 * - sampling draws [parent] first (seamless fallback when [overlay] is transparent at rest or
 *   outside its bounds) and [overlay] on top,
 * - consumer tracking propagates through [DelegatingBackdrop] to [overlay] and its upstream
 *   [LayerBackdrop].
 */
@OptIn(InternalCouiBlurApi::class)
@Stable
private class LayeredBackdrop(
    private val parent: Backdrop,
    override val upstreamBackdrop: LayerBackdrop,
) : DelegatingBackdrop {

    override val isCoordinatesDependent: Boolean
        get() = parent.isCoordinatesDependent || upstreamBackdrop.isCoordinatesDependent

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
        with(parent) {
            drawBackdrop(
                density = density,
                coordinates = coordinates,
                layerBlock = layerBlock,
                downscaleFactor = downscaleFactor,
            )
        }
        with(upstreamBackdrop) {
            drawBackdrop(
                density = density,
                coordinates = coordinates,
                layerBlock = layerBlock,
                downscaleFactor = downscaleFactor,
            )
        }
    }
}

/**
 * Returns a [Backdrop] that draws [parent] followed by [overlay].
 *
 * Attach [overlay] (created via `rememberLayerBackdrop(upstream = parentLayer)`) to an app bar's
 * material layer so controls sitting above the bar sample the bar's actual blurred & gradient-tinted
 * output instead of re-sampling raw page content.
 */
@Composable
fun rememberLayeredBackdrop(
    parent: Backdrop,
    overlay: LayerBackdrop,
): Backdrop = remember(parent, overlay) {
    LayeredBackdrop(parent = parent, upstreamBackdrop = overlay)
}

/**
 * Returns whether [this] already composites a recorded overlay layer over a parent backdrop
 * (created via [rememberLayeredBackdrop]). Used by components such as `StickySegmentTabBarOverlay`
 * to avoid applying a redundant synthetic veil on top of an already-recorded top bar material.
 */
@InternalCouiBlurApi
fun Backdrop.isLayeredBackdrop(): Boolean = this is LayeredBackdrop
