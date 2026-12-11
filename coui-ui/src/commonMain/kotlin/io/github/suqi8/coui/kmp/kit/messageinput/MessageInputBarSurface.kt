// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.messageinput

// Ported from COUI-Kit (ItosEO/COUI-Kit) coui/src/main/java/com/itos/coui/messageinput/MessageInputBarSurface.kt.

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.onConsumedWindowInsetsChanged
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.couiBackdrop
import io.github.suqi8.coui.kmp.kit.backdrop.rememberCouiBackdrop

/**
 * Full-width bottom gradient scrim container that stacks the page [backdrop] into a local
 * [CouiBackdrop] sampled exclusively by the floating input capsule without self-recording.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MessageInputBarSurface(
    backdrop: CouiBackdrop?,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable (CouiBackdrop) -> Unit,
) {
    val navigation = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
    val remaining = remember(navigation) { MutableWindowInsets(navigation) }
    val surfaceBackdrop = rememberCouiBackdrop(parent = backdrop, diagnosticName = "MessageInputBarSurface")
    surfaceBackdrop.RetainWhileComposed()
    Box(
        modifier
            .fillMaxWidth()
            .onConsumedWindowInsetsChanged { remaining.insets = navigation.exclude(it) },
    ) {
        Spacer(
            Modifier
                .matchParentSize()
                .couiBackdrop(surfaceBackdrop)
                .drawWithCache {
                    val gap = remaining.getBottom(this).toFloat().coerceAtMost(size.height)
                    val bottom = size.height - gap
                    val top = CouiMessageInputBarDefaults.surfaceGradientTop.toPx().coerceAtMost(bottom)
                    val gradient = Brush.verticalGradient(colors, startY = top, endY = bottom)
                    onDrawBehind {
                        if (bottom > top) {
                            drawRect(gradient, topLeft = Offset(0f, top), size = Size(size.width, bottom - top))
                        }
                        if (gap > 0f) {
                            drawRect(colors.last(), topLeft = Offset(0f, bottom), size = Size(size.width, gap))
                        }
                    }
                },
        )
        Box(Modifier.windowInsetsPadding(navigation)) {
            content(surfaceBackdrop)
        }
    }
}
