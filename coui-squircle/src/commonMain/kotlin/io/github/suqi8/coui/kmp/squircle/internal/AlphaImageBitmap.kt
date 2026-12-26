// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.squircle.internal

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shader

/**
 * Creates a [size]×[size] alpha-only [ImageBitmap] from [alphaBytes] (one byte per pixel). The value
 * lives in the alpha channel only — consumers must read it via `.a` (RGB is zero). Per-platform
 * because commonMain has no raw pixel writer.
 */
internal expect fun makeAlphaImageBitmap(size: Int, alphaBytes: ByteArray): ImageBitmap

/**
 * Wraps [image] as a hardware-LINEAR-sampled [Shader], so the shader does one bilinear tap per corner
 * pixel instead of a hand-written 4-tap. Per-platform: Compose's `ImageShader` factory has no sampling param.
 */
internal expect fun makeLinearShader(image: ImageBitmap): Shader

/**
 * Whether [squircleClip] / [squircleSurface] should mask corners through a
 * `CompositingStrategy.Offscreen` + `BlendMode.DstIn` runtime shader pass.
 *
 * True on Android HWUI (which caches Offscreen RenderNodes across scroll frames). False on Skiko /
 * iOS Metal, where `CompositingStrategy.Offscreen` allocates a fresh `saveLayer` render target on
 * every draw and every `LayerBackdrop` replay — using [SquircleShape] clipping avoids ~16–32 extra
 * Metal render passes per scroll frame while preserving the exact Lp superellipse geometry.
 */
internal expect val useOffscreenSquircleShaderMask: Boolean

internal expect val useHardwareRoundedCornerClip: Boolean
