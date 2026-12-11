// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.messageinput

// Ported from COUI-Kit (ItosEO/COUI-Kit) coui/src/main/java/com/itos/coui/messageinput/CouiMessageInputBarDefaults.kt.

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.kit.effect.CouiFloatingMaterial
import io.github.suqi8.coui.kmp.kit.effect.CouiFloatingShadow
import io.github.suqi8.coui.kmp.kit.shape.CouiCapsuleShape
import io.github.suqi8.coui.kmp.kit.shape.CouiCornerWeight
import io.github.suqi8.coui.kmp.kit.shape.CouiShape
import io.github.suqi8.coui.kmp.kit.text.couiTextStyle
import io.github.suqi8.coui.kmp.kit.theme.CouiTheme
import io.github.suqi8.coui.kmp.theme.COUITheme

@Immutable
internal data class CouiMessageInputBarColors(
    val content: Color,
    val hint: Color,
    val cursor: Color,
    val pressedIcon: Color,
)

internal object CouiMessageInputBarDefaults {
    val cornerRadius = 25.dp
    val shape: Shape = CouiCapsuleShape
    internal val multilineShape = CouiShape(cornerRadius, cornerWeight = CouiCornerWeight)
    val minHeight = 50.dp
    val surfacePadding = PaddingValues(start = 16.dp, top = 28.dp, end = 16.dp, bottom = 16.dp)
    internal val surfaceGradientTop = 6.dp
    internal val leadingActionSize = 40.dp
    internal val actionSize = 48.dp
    internal val iconSize = 24.dp
    internal val textStartWithLeadingAction = 46.dp
    internal val textStart = 16.dp
    internal val textEnd = 16.dp
    internal val textActionSpacing = 8.dp
    internal val leadingActionStart = 6.dp
    internal val leadingActionBottom = 5.dp
    internal val actionsEnd = 2.dp
    internal val actionsBottom = 1.dp
    internal val actionSpacing = (-10).dp
    internal val textPadding = 14.dp
    internal val placeholderOffsetY = (-0.5).dp
    internal const val actionDurationMillis = 280
    internal const val hiddenIconScale = 0.8f

    internal fun backgroundColor(dark: Boolean): Color = Color(if (dark) 0xFA1E1E1E else 0xFAFAFAFA)

    @Composable
    internal fun surfaceColors(dark: Boolean, blurEnabled: Boolean): List<Color> {
        val background = CouiTheme.colorSchemeFor(dark).background
        return remember(dark, blurEnabled, background) {
            when {
                dark && !blurEnabled -> listOf(background, background)
                dark -> listOf(Color.Transparent, Color(0xCC19191A))
                blurEnabled -> listOf(Color(0x00F0F1F2), Color(0xFFF0F1F2))
                else -> listOf(Color(0x00C2C2C2), Color(0xCCF0F1F2))
            }
        }
    }

    @Composable
    fun colors(dark: Boolean = CouiTheme.isDark): CouiMessageInputBarColors {
        val theme = CouiTheme.colorSchemeFor(dark)
        val primary = if (dark == CouiTheme.isDark) COUITheme.colorScheme.primary else theme.accent
        return CouiMessageInputBarColors(
            content = theme.onSurface,
            hint = theme.onSurface.copy(alpha = if (dark) 0.3f else 0.26f),
            cursor = primary,
            pressedIcon = theme.onSurface.copy(alpha = 138f / 255f),
        )
    }

    @Composable
    fun textStyle(): TextStyle {
        val density = LocalDensity.current
        val family = CouiTheme.typography.body.fontFamily
        return remember(density, family) {
            val pixels = 16f * density.density
            val style = couiTextStyle("sans-serif-medium", 500, pixels, 1f, includeFontPadding = true, density = density)
            style.copy(
                fontFamily = family ?: style.fontFamily,
                lineHeight = with(density) { (style.lineHeight.toPx() + 3.dp.toPx()).toSp() },
            )
        }
    }

    @Composable
    fun placeholderStyle(): TextStyle {
        val density = LocalDensity.current
        val family = CouiTheme.typography.body.fontFamily
        return remember(density, family) {
            val pixels = with(density) { 16.sp.toPx() }
            val style = couiTextStyle("sans-serif-medium", 500, pixels, 1f, includeFontPadding = true, density = density)
            style.copy(fontFamily = family ?: style.fontFamily)
        }
    }

    fun material(dark: Boolean): CouiFloatingMaterial = CouiFloatingMaterial(
        firstColor = Color(if (dark) 0x80666666 else 0xB3666666),
        firstBlendMode = if (dark) BlendMode.Overlay else BlendMode.ColorDodge,
        secondColor = Color(if (dark) 0xB3262626 else 0x99F5F5F5),
        secondBlendMode = BlendMode.Luminosity,
        blurRadius = 25f,
        edgeAlpha = if (dark) 0.8f else 0.25f,
        edgeWidthDp = 2.5f,
        innerGlowAlpha = if (dark) 0.03f else 0.1f,
    )

    fun shadow(dark: Boolean, density: Float, contourGlowEnabled: Boolean): CouiFloatingShadow {
        fun pixelSize(dp: Float): Float {
            val px = dp * density
            return (if (px >= 0f) px + 0.5f else px - 0.5f).toInt().toFloat()
        }
        val shadowAlpha = when {
            contourGlowEnabled -> 45f
            dark -> 120f
            else -> 40f
        }
        return CouiFloatingShadow(
            elevation = pixelSize(if (contourGlowEnabled) 24f else 350f),
            color = Color.Black.copy(alpha = shadowAlpha / 255f),
            lightY = pixelSize(if (contourGlowEnabled) -320f else -160f),
            lightZ = if (contourGlowEnabled) 0f else pixelSize(10000f),
            lightRadius = pixelSize(if (contourGlowEnabled) 1600f else 2000f),
            causticColor = Color(0x42FFFFFF),
            // Preserve integer truncation from Android dimension offset rounding.
            layout = Rect(0f, 0f, 0f, (4.9f * density).toInt().toFloat()),
            sdf = 10.4f * density,
            smoothCorner = true,
        )
    }
}
