// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal const val DUAL_TONE_SECONDARY_ALPHA = 0.38f
internal const val UNIFIED_STROKE_WIDTH = 1.8f

internal data class VectorLayer(
    val path: String,
    val alpha: Float = 1f,
    val evenOdd: Boolean = false,
    val strokeWidth: Float = 0f,
)

internal fun dualToneVector(
    name: String,
    layers: List<VectorLayer>,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        layers.forEach { layer ->
            if (layer.strokeWidth > 0f) {
                addPath(
                    pathData = addPathNodes(layer.path),
                    stroke = SolidColor(Color.Black),
                    strokeAlpha = layer.alpha,
                    strokeLineWidth = layer.strokeWidth,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            } else {
                addPath(
                    pathData = addPathNodes(layer.path),
                    fill = SolidColor(Color.Black),
                    fillAlpha = layer.alpha,
                    pathFillType = if (layer.evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
                )
            }
        }
    }.build()

internal fun outlineVector(
    name: String,
    paths: List<String>,
    strokeWidth: Float = UNIFIED_STROKE_WIDTH,
    strokeLineCap: StrokeCap = StrokeCap.Round,
    strokeLineJoin: StrokeJoin = StrokeJoin.Round,
    autoMirror: Boolean = false,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply {
        paths.forEach { pathData ->
            addPath(
                pathData = addPathNodes(pathData),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = strokeLineCap,
                strokeLineJoin = strokeLineJoin,
            )
        }
    }.build()

internal fun outlineVector(
    name: String,
    strokeWidth: Float = UNIFIED_STROKE_WIDTH,
    strokeLineCap: StrokeCap = StrokeCap.Round,
    strokeLineJoin: StrokeJoin = StrokeJoin.Round,
    autoMirror: Boolean = false,
    shape: PathBuilder.() -> Unit,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = strokeLineCap,
            strokeLineJoin = strokeLineJoin,
            pathBuilder = shape,
        )
    }.build()

internal fun solidVector(
    name: String,
    path: String,
    defaultWidth: Dp = 24.dp,
    defaultHeight: Dp = 24.dp,
    viewportWidth: Float = 24f,
    viewportHeight: Float = 24f,
    fillAlpha: Float = 1f,
    evenOdd: Boolean = false,
    autoMirror: Boolean = false,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = defaultWidth,
        defaultHeight = defaultHeight,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight,
        autoMirror = autoMirror,
    ).addPath(
        pathData = addPathNodes(path),
        fill = SolidColor(Color.Black),
        fillAlpha = fillAlpha,
        pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
    ).build()

internal fun solidVector(
    name: String,
    autoMirror: Boolean = false,
    shape: PathBuilder.() -> Unit,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            pathFillType = PathFillType.NonZero,
            pathBuilder = shape,
        )
    }.build()

/** Material Symbols use a 960x960 grid with y coordinates running from -960 to 0. */
internal fun symbolVector(
    name: String,
    path: String,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 960f,
        viewportHeight = 960f,
    ).apply {
        group(translationY = 960f) {
            addPath(
                pathData = addPathNodes(path),
                fill = SolidColor(Color.Black),
            )
        }
    }.build()

internal fun circlePath(cx: Float, cy: Float, r: Float): String =
    "M${cx - r},$cy A$r,$r 0 1,0 ${cx + r},$cy A$r,$r 0 1,0 ${cx - r},$cy Z"

internal fun roundedRectPath(x: Float, y: Float, w: Float, h: Float, r: Float): String {
    val rr = r.coerceAtMost(minOf(w, h) / 2f)
    val x2 = x + w
    val y2 = y + h
    return "M${x + rr},$y H${x2 - rr} A$rr,$rr 0 0,1 $x2,${y + rr} V${y2 - rr} " +
        "A$rr,$rr 0 0,1 ${x2 - rr},$y2 H${x + rr} A$rr,$rr 0 0,1 $x,${y2 - rr} " +
        "V${y + rr} A$rr,$rr 0 0,1 ${x + rr},$y Z"
}

/** Shared outline/solid contour for bottom navigation Feed (house with doorway notch). */
internal val NavFeedShape: PathBuilder.() -> Unit = {
    moveTo(12f, 3f)
    lineTo(20.7f, 10.4f)
    lineTo(20.7f, 17.8f)
    curveTo(20.7f, 19.2f, 20.3f, 20.2f, 19.1f, 20.6f)
    curveTo(18.4f, 20.85f, 17.4f, 20.85f, 15.3f, 20.85f)
    lineTo(14.4f, 20.85f)
    lineTo(14.4f, 16.6f)
    curveTo(14.4f, 15.3f, 13.3f, 14.2f, 12f, 14.2f)
    curveTo(10.7f, 14.2f, 9.6f, 15.3f, 9.6f, 16.6f)
    lineTo(9.6f, 20.85f)
    lineTo(8.7f, 20.85f)
    curveTo(6.6f, 20.85f, 5.6f, 20.85f, 4.9f, 20.6f)
    curveTo(3.7f, 20.2f, 3.3f, 19.2f, 3.3f, 17.8f)
    lineTo(3.3f, 10.4f)
    close()
}

/** Shared outline/solid contour for bottom navigation Messages (speech bubble with lower-left tail). */
internal val NavMessagesShape: PathBuilder.() -> Unit = {
    moveTo(6.9f, 4.2f)
    horizontalLineTo(17.1f)
    curveTo(19.2f, 4.2f, 20.8f, 5.8f, 20.8f, 7.9f)
    verticalLineTo(13.5f)
    curveTo(20.8f, 15.6f, 19.2f, 17.2f, 17.1f, 17.2f)
    horizontalLineTo(11.3f)
    lineTo(7.1f, 20.6f)
    verticalLineTo(17.2f)
    horizontalLineTo(6.9f)
    curveTo(4.8f, 17.2f, 3.2f, 15.6f, 3.2f, 13.5f)
    verticalLineTo(7.9f)
    curveTo(3.2f, 5.8f, 4.8f, 4.2f, 6.9f, 4.2f)
    close()
}

/** Shared outline/solid contour for bottom navigation Profile (head and shoulders). */
internal val NavProfileShape: PathBuilder.() -> Unit = {
    moveTo(12f, 4.3f)
    curveTo(14.2f, 4.3f, 16f, 6.1f, 16f, 8.3f)
    curveTo(16f, 10.5f, 14.2f, 12.3f, 12f, 12.3f)
    curveTo(9.8f, 12.3f, 8f, 10.5f, 8f, 8.3f)
    curveTo(8f, 6.1f, 9.8f, 4.3f, 12f, 4.3f)
    close()
    moveTo(4.4f, 20.9f)
    curveTo(4.4f, 16.7f, 7.8f, 13.9f, 12f, 13.9f)
    curveTo(16.2f, 13.9f, 19.6f, 16.7f, 19.6f, 20.9f)
    close()
}
