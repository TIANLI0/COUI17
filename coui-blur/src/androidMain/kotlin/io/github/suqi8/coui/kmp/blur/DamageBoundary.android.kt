// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.blur

import android.graphics.RenderNode
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.ceil

internal actual fun createDamageBoundaryLayer(): DamageBoundaryLayer? = AndroidDamageBoundaryLayer()

private class AndroidDamageBoundaryLayer : DamageBoundaryLayer {
    // HWUI clips damage at a node only through clipToBounds (RenderProperties::getClipDamageToBounds);
    // a Compose GraphicsLayer always clips through an outline instead. Created on the first
    // hardware draw: a software canvas (a bitmap capture, a host-side test) never needs one.
    private var renderNode: RenderNode? = null

    override fun drawBounded(scope: ContentDrawScope, pad: Int): Boolean {
        val target = scope.drawContext.canvas.nativeCanvas
        if (!target.isHardwareAccelerated) return false
        val node = renderNode ?: RenderNode("damageBoundary").also {
            it.setClipToBounds(true)
            renderNode = it
        }
        val width = ceil(scope.size.width).toInt() + 2 * pad
        val height = ceil(scope.size.height).toInt() + 2 * pad
        node.setPosition(-pad, -pad, width - pad, height - pad)
        val recording = node.beginRecording(width, height)
        try {
            scope.draw(scope, scope.layoutDirection, Canvas(recording), Size(width.toFloat(), height.toFloat())) {
                translate(pad.toFloat(), pad.toFloat()) {
                    scope.drawContent()
                }
            }
        } finally {
            node.endRecording()
        }
        target.drawRenderNode(node)
        return true
    }

    override fun release() {
        renderNode?.discardDisplayList()
        renderNode = null
    }
}
