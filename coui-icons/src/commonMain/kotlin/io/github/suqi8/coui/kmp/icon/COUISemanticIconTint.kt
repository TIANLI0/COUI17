// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon

import androidx.compose.ui.graphics.Color

/**
 * ColorOS 17 semantic 6-tint functional color palette for dual-tone settings and hub entry icons.
 *
 * Each tint provides calibrated light and dark values so icons remain legible on dark cards:
 * - [Green]: app behavior, messaging channels, spatial location, and live resources
 * - [Blue]: core backbone, connectivity, account identity, and personal records
 * - [Orange]: visual personalization, interaction feel, creation, and warm feedback
 * - [Yellow]: luminance/display, starred collections, and spotlight discovery
 * - [Red]: high emotion or safety alert (use sparingly, never as generic filler)
 * - [Neutral]: system updates, about device, and catch-all metadata
 */
enum class COUISemanticIconTint(
    val light: Color,
    val dark: Color,
) {
    Green(Color(0xFF00BD13), Color(0xFF24B232)),
    Blue(Color(0xFF0080FF), Color(0xFF1A8CFF)),
    Orange(Color(0xFFFF7700), Color(0xFFF08222)),
    Yellow(Color(0xFFFFB200), Color(0xFFE5A100)),
    Red(Color(0xFFEB3B2F), Color(0xFFEB493D)),
    Neutral(Color(0xFF5C6066), Color(0xFF9EA4AD)),
    ;

    /** Resolves the tint color for the current [dark] theme state. */
    fun resolve(dark: Boolean): Color = if (dark) this.dark else light
}

/**
 * Presentation style for semantic settings and hub entry icons.
 *
 * - [Colorful]: ColorOS 17 6-tint semantic mapping via [COUISemanticIconTint]
 * - [Monochrome]: uniform foreground tint (e.g. `COUITheme.colorScheme.onBackground`)
 * - [Accent]: theme primary accent tint (e.g. `COUITheme.colorScheme.primary`)
 */
enum class COUISemanticIconStyle {
    Colorful,
    Monochrome,
    Accent,
}
