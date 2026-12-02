// Copyright 2026, COUI17 contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.tianli0.coui17.patterns

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.blur.damageBoundary
import io.github.suqi8.coui.kmp.theme.COUITheme

/** One sweep of [shimmer] across its line, in milliseconds (the pause between sweeps comes on top). */
const val ShimmerSweepMillis = 1_400

/**
 * "Still working on it" on a line of text (a "Thinking…" or "Replying…" label): a band of
 * [highlight] sweeps across the text from start to end, then rests a moment and sweeps again.
 * Only the glyphs take the colour (the band is blended onto what the text drew), so give the text
 * itself a dimmer colour, such as the summary colour, and the band reads as light running over
 * it. With [active] false nothing is added and the text stays as it is.
 *
 * The animation runs in the draw phase only (no recomposition) inside a damage boundary, so a
 * sweeping label does not re-render the blur surfaces over its page on every frame.
 */
fun Modifier.shimmer(active: Boolean, highlight: Color = Color.Unspecified): Modifier =
    if (!active) {
        this
    } else {
        composed {
            val band = if (highlight.isSpecified) highlight else COUITheme.colorScheme.onSurface
            val transition = rememberInfiniteTransition(label = "shimmer")
            val progress by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(ShimmerSweepMillis, delayMillis = 500, easing = LinearEasing)),
                label = "shimmer-progress",
            )
            damageBoundary()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val width = maxOf(size.width * 0.4f, 56.dp.toPx())
                    // From fully before the text to fully past it, so each sweep starts and ends unseen.
                    val center = -width + progress * (size.width + 2 * width)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(band.copy(alpha = 0f), band, band.copy(alpha = 0f)),
                            startX = center - width / 2,
                            endX = center + width / 2,
                        ),
                        blendMode = BlendMode.SrcAtop,
                    )
                }
        }
    }

/**
 * A status dot that breathes while [active]: a halo of the dot's [color] grows out of it and fades,
 * once every 1.6 s, as ColorOS draws a live recording or a running task. At rest it is a plain
 * [StatusDot]. The halo draws outside the [size] box (up to [PulseDotHaloScale] times the dot), so
 * leave that much room around it or let it overlap its neighbours.
 */
@Composable
fun PulseDot(color: Color, active: Boolean, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    if (!active) {
        StatusDot(color, modifier, size)
        return
    }
    val transition = rememberInfiniteTransition(label = "pulse-dot")
    val halo by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_600, easing = LinearEasing), RepeatMode.Restart, StartOffset(0)),
        label = "pulse-dot-halo",
    )
    Canvas(modifier.size(size).damageBoundary(overflow = size * ((PulseDotHaloScale - 1f) / 2f) + 1.dp)) {
        val r = this.size.minDimension / 2
        val f = halo
        // Ease out: the halo leaves the dot quickly and slows as it fades.
        val grown = 1f - (1f - f) * (1f - f)
        drawCircle(color.copy(alpha = color.alpha * 0.45f * (1f - f)), radius = r * (1f + (PulseDotHaloScale - 1f) * grown), center = Offset(this.size.width / 2, this.size.height / 2))
        drawCircle(color, radius = r)
    }
}

/** How far [PulseDot]'s halo reaches, as a multiple of the dot's diameter. */
const val PulseDotHaloScale = 2.4f
