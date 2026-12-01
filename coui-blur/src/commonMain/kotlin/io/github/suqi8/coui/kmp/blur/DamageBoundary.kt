// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.blur

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Keeps what this element redraws from damaging the whole window and every blur surface.
 *
 * A [LayerBackdrop] draws the content it records more than once per frame: on screen, and again
 * inside each surface that samples it. HWUI cannot tell how much of a render node changed when it
 * meets that node a second time in one frame, so it hands the node's parent unbounded damage; and
 * no Compose layer stops it on the way up, because HWUI only clips damage at a node that clips to
 * its bounds, while a Compose layer clips through its outline (`clip = true` always sets one). One
 * small animation inside a recorded page — a spinner, a looping glyph — therefore redraws the whole
 * window and re-renders every blur surface over the page on each frame it runs, even where nothing
 * under the glass changed.
 *
 * This modifier draws the rest of the chain inside a render node that does clip to its bounds,
 * wrapped around a second layer that takes the redraws. A redraw then damages only this element's
 * bounds expanded by [overflow]: blur surfaces elsewhere keep their rendered blur, a surface over
 * the element still updates. Nothing is drawn differently — the clip lies [overflow] outside the
 * bounds, so set [overflow] to cover whatever the content paints beyond them (half a stroke on the
 * rim, a shadow). Without a hardware canvas the content is drawn directly.
 *
 * Use it on small elements that redraw on their own while the page around them stands still.
 */
fun Modifier.damageBoundary(overflow: Dp = 0.dp): Modifier =
    this then DamageBoundaryElement(overflow) then Modifier.graphicsLayer()

/** A platform render node that clips (and so bounds damage) to its own rectangle. */
internal interface DamageBoundaryLayer {
    /**
     * Records [scope]'s remaining content into the node, [pad] px larger on every side, and draws
     * the node; returns `false`, having drawn nothing, when the target canvas cannot hold a node.
     */
    fun drawBounded(scope: ContentDrawScope, pad: Int): Boolean

    fun release()
}

/** `null` where the platform has no such node; the content is then drawn as is. */
internal expect fun createDamageBoundaryLayer(): DamageBoundaryLayer?

private class DamageBoundaryElement(val overflow: Dp) : ModifierNodeElement<DamageBoundaryNode>() {
    override fun create(): DamageBoundaryNode = DamageBoundaryNode(overflow)

    override fun update(node: DamageBoundaryNode) {
        if (node.overflow != overflow) {
            node.overflow = overflow
            node.invalidateDraw()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "damageBoundary"
        properties["overflow"] = overflow
    }

    override fun equals(other: Any?): Boolean = other is DamageBoundaryElement && other.overflow == overflow

    override fun hashCode(): Int = overflow.hashCode()
}

private class DamageBoundaryNode(var overflow: Dp) : Modifier.Node(), DrawModifierNode {
    private var layer: DamageBoundaryLayer? = null
    private var unsupported = false

    override fun onDetach() {
        layer?.release()
        layer = null
    }

    override fun ContentDrawScope.draw() {
        if (unsupported || size.width <= 0f || size.height <= 0f) {
            drawContent()
            return
        }
        val boundary = layer ?: createDamageBoundaryLayer()?.also { layer = it }
        if (boundary == null) {
            unsupported = true
            drawContent()
            return
        }
        if (!boundary.drawBounded(this, overflow.roundToPx().coerceAtLeast(0))) {
            drawContent()
        }
    }
}
