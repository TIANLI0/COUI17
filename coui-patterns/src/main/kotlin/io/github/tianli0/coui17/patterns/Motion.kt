// Copyright 2026, COUI17 contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.tianli0.coui17.patterns

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import io.github.suqi8.coui.kmp.blur.damageBoundary
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * The timing and band of [shimmer], after the shimmer of Happy (slopus/happy, MIT; its desktop's
 * `ShimmerText`): one sweep takes 1.6 s, linear, with no rest between sweeps; the band's centre
 * travels from half the text's width before it to half past it, so it is clear of the text at both
 * ends of the loop, and fades out 0.3 of the text's width to each side.
 */
object ShimmerDefaults {
    const val SweepMillis = 1_600

    /** From the band's centre to where it has faded back into the letters, in text widths. */
    const val BandHalfWidth = 0.3f

    /** How much of the ink is left in the band: the letters keep their colour and a pale band wipes through. */
    const val SheenInk = 0.15f

    /** The band for text in [ink] over [ground]: nearly the ground, so it reads as light passing over. */
    fun sheen(ink: Color, ground: Color): Color = lerp(ground, ink, SheenInk)
}

/**
 * "Still working on it", on the text itself and nothing else: a pale band wipes through the
 * letters from start to end, again and again (the only work-in-progress motion of the app: no
 * dots, no spinners). The letters keep their own colour; [highlight] is the band, by default
 * [ShimmerDefaults.sheen] of the body colour over the page background — pass the sheen of the
 * text's own ink and ground when they differ. Only the glyphs take it (SrcAtop on an offscreen
 * layer). With [active] false nothing is added and nothing animates.
 *
 * The sweep runs in the draw phase only (no recomposition, no relayout) inside a damage boundary,
 * so a sweeping label does not re-render the blur surfaces over its page on every frame.
 */
fun Modifier.shimmer(active: Boolean, highlight: Color = Color.Unspecified): Modifier =
    if (!active) {
        this
    } else {
        composed {
            val band = if (highlight.isSpecified) {
                highlight
            } else {
                ShimmerDefaults.sheen(COUITheme.colorScheme.onSurface, COUITheme.colorScheme.background)
            }
            val transition = rememberInfiniteTransition(label = "shimmer")
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(ShimmerDefaults.SweepMillis, easing = LinearEasing)),
                label = "shimmer-phase",
            )
            damageBoundary()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val width = size.width
                    if (width <= 0f) return@drawWithContent
                    val center = (-0.5f + 2f * phase) * width
                    val half = ShimmerDefaults.BandHalfWidth * width
                    if (center + half <= 0f || center - half >= width) return@drawWithContent
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to band.copy(alpha = 0f),
                            0.5f to band,
                            1f to band.copy(alpha = 0f),
                            startX = center - half,
                            endX = center + half,
                        ),
                        blendMode = BlendMode.SrcAtop,
                    )
                }
        }
    }
