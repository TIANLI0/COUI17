// Copyright 2026, COUI17 contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.LayoutCoordinates
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurBlendMode
import io.github.suqi8.coui.kmp.blur.BlurDefaults
import io.github.suqi8.coui.kmp.blur.textureBlur

internal val LocalWindowSheetGlass = staticCompositionLocalOf<WindowSheetGlass?> { null }

/** A window-sized recording of the host material, shared by the panel and its toolbar buttons. */
@Stable
internal class WindowSheetGlass(
    private val layer: GraphicsLayer,
    private val sheetTranslation: () -> Float,
) {
    private var origin by mutableStateOf(Offset.Unspecified)

    fun Modifier.recordWindowSheetGlass() = onGloballyPositioned { origin = it.localToRoot(Offset.Zero) }
        // A moving sheet or scrim must not re-record the full-window blur.
        .graphicsLayer()
        .drawWithContent {
            // Only the sheet's silhouette is visible. The recording itself stays fixed in the window.
            layer.record { this@drawWithContent.drawContent() }
        }

    @Composable
    fun Modifier.sample(fallback: Color, tint: Color = Color.Transparent, followsSheet: Boolean = true): Modifier {
        var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
        return onGloballyPositioned { coordinates = it }.drawBehind {
            // Compositor translation doesn't need a layout pass. Observe it in draw so the
            // crop still follows the sheet even when its layout coordinates aren't republished.
            if (followsSheet) sheetTranslation()
            drawRect(fallback)
            val windowOrigin = origin
            val sampleOrigin = coordinates?.takeIf { it.isAttached }?.localToRoot(Offset.Zero) ?: Offset.Unspecified
            if (windowOrigin.isSpecified && sampleOrigin.isSpecified && layer.size.width > 0) {
                val offset = windowOrigin - sampleOrigin
                translate(offset.x, offset.y) { drawLayer(layer) }
                drawRect(tint)
            }
        }.graphicsLayer()
    }
}

@Composable
internal fun rememberWindowSheetGlass(sheetTranslation: () -> Float): WindowSheetGlass {
    val layer = rememberGraphicsLayer()
    return remember(layer, sheetTranslation) { WindowSheetGlass(layer, sheetTranslation) }
}

@Composable
internal fun WindowSheetGlassSource(
    glass: WindowSheetGlass,
    host: Backdrop,
    dark: Boolean,
    modifier: Modifier,
) {
    val colors = BlurDefaults.blurColors(blendColors = if (dark) DarkSheetMaterial else LightSheetMaterial)
    Box(
        modifier = with(glass) { modifier.recordWindowSheetGlass() }.textureBlur(
            backdrop = host,
            shape = RectangleShape,
            blurRadius = BottomSheetDefaults.blurRadius(),
            colors = colors,
        ),
    )
}

// COUI-Kit BottomSheet mixes its base grey first, then applies the theme's window material blend.
private val LightSheetMaterial = listOf(
    BlendColorEntry(Color(0xDCC8C8C8)),
    BlendColorEntry(Color(0x376E6E6E), BlurBlendMode.ColorDodge),
)

private val DarkSheetMaterial = listOf(
    BlendColorEntry(Color(0xA4515151)),
    BlendColorEntry(Color(0xB30F0F0F), BlurBlendMode.Overlay),
)
