// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Log
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt

private const val TAG = "COUIAppBarBlur"
private const val BLUR_ALPHA_STEPS = 32

/**
 * `AppBarBlurParams` defaults (`appBarBlurParamsDefault`), read from [AppBarGlassDefaults] so the
 * native and engine paths cannot drift apart: start radius 30px, end radius 0px, speed 3. These are
 * handed to the framework unchanged; it is the framework's own blur that consumes them, so they need
 * no tuning against COUI's engine.
 */
private val NATIVE_START_BLUR_RADIUS_PX: Float get() = AppBarGlassDefaults.GradientBlurRadiusPx
private val NATIVE_END_BLUR_RADIUS_PX: Float get() = AppBarGlassDefaults.GradientEndBlurRadiusPx
private val NATIVE_GRADIENT_BLUR_SPEED: Float get() = AppBarGlassDefaults.GradientBlurSpeed

/**
 * A way to put a gradient blur on the overlay view's RenderNode as a backdrop effect, so HWUI blurs
 * what is already drawn behind the view on the RenderThread in the same frame.
 */
private interface BackdropBlurApi {
    /** Whether the effect depends on the view's height and has to be set again when it changes. */
    val sizeDependent: Boolean

    fun apply(view: View, fraction: Float)

    fun clear(view: View)
}

/**
 * The vendor gradient-blur APIs `AppBarBlurHelper.applyGradientBlurRenderEffect` calls, resolved once
 * and invoked reflectively.
 *
 * `COUIMaterialEffect.canApplyBackgroundRenderEffect` only gates the call on the OplusView sub-SDK
 * being at least 33.34, and that is where the classes start to exist, not where the effect works for
 * a third-party Compose host: ColorOS 16 (SDK 37 / 38) resolves both classes, yet the backdrop it
 * samples through `AndroidView` comes out black and paints the whole app bar dark. ColorOS 17
 * (SDK 40, `OplusBuild.VERSION.OS_17_0`) is the first release where the effect composites the way
 * the bar needs, so the renderer is only built from SDK 40 on; below it there is none and
 * [AppBarMaterial] keeps COUI's own engine.
 */
private class OplusGradientBlurApi : BackdropBlurApi {
    private val renderEffect = Class.forName("android.graphics.RenderEffect")
    private val create = Class.forName("com.oplus.graphics.OplusRenderEffect").getMethod(
        "createGradientBlurEffect",
        Float::class.javaPrimitiveType,
        Float::class.javaPrimitiveType,
        Boolean::class.javaPrimitiveType,
        Float::class.javaPrimitiveType,
    )
    private val set = Class.forName("com.oplus.view.OplusViewBackgroundRenderEffect")
        .getMethod("setBackgroundRenderEffect", renderEffect, View::class.java)

    init {
        val version = Class.forName("com.oplus.os.OplusBuild\$VERSION")
        val major = version.getField("SDK_VERSION").getInt(null)
        val sub = version.getField("SDK_SUB_VERSION").getInt(null)
        // SDK 40 is ColorOS 17 (`OplusBuild.VERSION.OS_17_0`); 37 / 38 are ColorOS 16.0 / 16.1,
        // which expose the same classes but composite the effect over a black backdrop.
        check(major >= 40) { "OplusView SDK $major.$sub below 40 (ColorOS 17)" }
    }

    private val cachedEffects = arrayOfNulls<Any>(BLUR_ALPHA_STEPS + 1)

    override val sizeDependent: Boolean get() = false

    override fun apply(view: View, fraction: Float) {
        val step = (fraction.coerceIn(0f, 1f) * BLUR_ALPHA_STEPS).roundToInt().coerceIn(0, BLUR_ALPHA_STEPS)
        if (step == 0) {
            set.invoke(null, null, view)
            return
        }
        val effect = cachedEffects[step] ?: run {
            val scale = step.toFloat() / BLUR_ALPHA_STEPS.toFloat()
            val startRadius = (NATIVE_START_BLUR_RADIUS_PX * scale).coerceAtLeast(1f)
            val endRadius = NATIVE_END_BLUR_RADIUS_PX * scale
            create.invoke(null, startRadius, endRadius, true, NATIVE_GRADIENT_BLUR_SPEED)
                .also { cachedEffects[step] = it }
        }
        set.invoke(null, effect, view)
    }

    override fun clear(view: View) {
        set.invoke(null, null, view)
    }
}

/**
 * `AppBarBlurOverlayView`: an empty view whose background is the alpha ramp and whose RenderNode
 * carries the gradient-blur backdrop effect. The effect is set once, when the view is first
 * attached; afterwards only [setAlpha] and the visibility change.
 */
private class AppBarBlurOverlayView(context: Context, private val api: BackdropBlurApi) : View(context) {
    private var effectApplied = false
    private var currentAlphaByte = 0
    private var appliedStep = 0
    private var rampColor = 0
    private var rampDark: Boolean? = null
    private var rampMidFraction = Float.NaN
    private var rampPainted: Boolean? = null
    var onInvalidated: (() -> Unit)? = null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        isClickable = false
        isFocusable = false
        setWillNotDraw(false)
        // Keep View.alpha permanently at 1f: ColorOS 17 drops OplusViewBackgroundRenderEffect
        // whenever View.alpha < 1f and snaps blur back on at alpha == 1f. Fade via background
        // drawable alpha and scaled gradient-blur radius instead.
        alpha = 1f
        visibility = INVISIBLE
    }

    fun setRamp(color: Int, dark: Boolean, alphaMidFraction: Float, paintRamp: Boolean) {
        if (color == rampColor && dark == rampDark && alphaMidFraction == rampMidFraction && paintRamp == rampPainted) return
        rampColor = color
        rampDark = dark
        rampMidFraction = alphaMidFraction
        rampPainted = paintRamp
        background = if (!paintRamp) {
            null
        } else {
            val stops = appBarBlurOverlayColorStops(Color(color), dark, alphaMidFraction)
            val positions = FloatArray(stops.size)
            val alphas = FloatArray(stops.size)
            val baseAlpha = Color(color).alpha.coerceAtLeast(1e-6f)
            // Mirror top-to-bottom stops into GradientBackgroundDrawable's bottom-to-top coordinate space.
            for (i in stops.indices) {
                val src = stops[stops.lastIndex - i]
                positions[i] = (1f - src.first).coerceIn(0f, 1f)
                alphas[i] = (src.second.alpha / baseAlpha).coerceIn(0f, 1f)
            }
            GradientBackgroundDrawable(color, positions, alphas).apply {
                alpha = currentAlphaByte
            }
        }
    }

    fun setOverlayAlpha(alphaByte: Int, notify: Boolean = false) {
        val q = alphaByte.coerceIn(0, 255)
        currentAlphaByte = q
        if (alpha != 1f) alpha = 1f
        val nextVisibility = if (q > 0) View.VISIBLE else View.INVISIBLE
        if (visibility != nextVisibility) visibility = nextVisibility
        background?.alpha = q
        if (q == 0) return
        val step = ((q * BLUR_ALPHA_STEPS + 127) / 255).coerceIn(1, BLUR_ALPHA_STEPS)
        if (isAttachedToWindow && step != appliedStep) {
            applyEffect(step, notify = notify)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (currentAlphaByte > 0) {
            val step = ((currentAlphaByte * BLUR_ALPHA_STEPS + 127) / 255).coerceIn(1, BLUR_ALPHA_STEPS)
            if (step != appliedStep) applyEffect(step, notify = true)
        }
    }

    // Without this, Android promotes the View to an offscreen saveLayer whenever 0 < alpha < 1,
    // which prevents OplusViewBackgroundRenderEffect from sampling the window backdrop during fade-ins.
    override fun hasOverlappingRendering(): Boolean = false

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (api.sizeDependent && h != oldh && currentAlphaByte > 0) {
            val step = ((currentAlphaByte * BLUR_ALPHA_STEPS + 127) / 255).coerceIn(1, BLUR_ALPHA_STEPS)
            applyEffect(step, notify = true)
        }
    }

    private fun applyEffect(step: Int, notify: Boolean) {
        val fraction = step.toFloat() / BLUR_ALPHA_STEPS.toFloat()
        runCatching { api.apply(this, fraction) }
            .onSuccess {
                effectApplied = true
                appliedStep = step
                if (notify) onInvalidated?.invoke()
            }
            .onFailure { Log.w(TAG, "Native gradient blur could not be applied", it) }
    }

    fun release() {
        if (effectApplied) runCatching { api.clear(this) }
        effectApplied = false
        appliedStep = 0
    }
}

/**
 * `GradientBackgroundDrawable` (`com.coui.appcompat.toolbar.GradientBackgroundDrawable`): the
 * overlay's alpha ramp, measured from the bottom edge up.
 *
 * The native class builds one `LinearGradient(0, height, 0, 0, colors, positions, CLAMP)` and fills
 * the bounds with it, so the alpha is **linear** between the stops. A monotone cubic through the
 * same stops — the earlier port of this class — overshoots the middle of the ramp: on the reference
 * device the native ramp at 40% up from the bottom edge is 0.70 while a cubic through
 * (0, 0) / (0.4, 0.7) / (1, 1) reads 0.85, and the device measurement fits the linear model to
 * within 0.02 everywhere. The native class also carries no dither, so neither does this one.
 */
private class GradientBackgroundDrawable(
    private val baseColor: Int,
    private val positions: FloatArray,
    private val alphas: FloatArray,
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var gradient: LinearGradient? = null
    private var gradientHeight = 0

    private fun applyAlphaToColor(alpha: Float): Int = (alpha.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255) shl 24 or (baseColor and 0xFFFFFF)

    private fun updateGradient(height: Int) {
        val colors = IntArray(alphas.size) { applyAlphaToColor(alphas[it]) }
        val shader = LinearGradient(
            0f,
            height.toFloat(),
            0f,
            0f,
            colors,
            positions,
            Shader.TileMode.CLAMP,
        )
        gradient = shader
        gradientHeight = height
        paint.shader = shader
    }

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        if (!bounds.isEmpty) updateGradient(bounds.height())
    }

    override fun draw(canvas: Canvas) {
        val bounds = bounds
        if (bounds.isEmpty) return
        if (gradient == null || gradientHeight != bounds.height()) updateGradient(bounds.height())
        canvas.drawRect(bounds, paint)
    }

    override fun setAlpha(alpha: Int) {
        val value = alpha.coerceIn(0, 255)
        if (paint.alpha == value) return
        paint.alpha = value
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

@Composable
internal actual fun rememberPlatformAppBarBackdropRenderer(): AppBarBackdropRenderer? = remember {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        null
    } else {
        val api = runCatching<BackdropBlurApi> { OplusGradientBlurApi() }
            .onFailure { Log.d(TAG, "Native gradient blur unavailable", it) }
            .getOrNull()
        api?.let(::AndroidAppBarBackdropRenderer)
    }
}

private class AndroidAppBarBackdropRenderer(private val api: BackdropBlurApi) : AppBarBackdropRenderer {
    @Composable
    override fun Material(
        containerColor: Color,
        dark: Boolean,
        alpha: () -> Float,
        modifier: Modifier,
        alphaMidFraction: Float,
        paintRamp: Boolean,
    ) {
        val color = containerColor.toArgb()
        val currentAlpha = rememberUpdatedState(alpha)
        val quantizedAlphaState = remember {
            derivedStateOf { (currentAlpha.value().coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255) }
        }
        var attachTick by remember { mutableIntStateOf(0) }
        val viewRef = remember { arrayOfNulls<AppBarBlurOverlayView>(1) }
        val rampKey = remember(color, dark, alphaMidFraction, paintRamp) { Any() }
        // The overlay is decorative and reaches past the bar over the list, so it must not take the
        // touches that start in that band.
        TouchTransparentInterop(
            modifier = modifier,
            drawTrigger = rampKey,
            drawRead = {
                attachTick
                viewRef[0]?.setOverlayAlpha(quantizedAlphaState.value, notify = false)
            },
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    AppBarBlurOverlayView(ctx, api).apply {
                        onInvalidated = { attachTick++ }
                        setRamp(color, dark, alphaMidFraction, paintRamp)
                        setOverlayAlpha(quantizedAlphaState.value, notify = false)
                        viewRef[0] = this
                    }
                },
                onRelease = { view ->
                    view.onInvalidated = null
                    if (viewRef[0] === view) viewRef[0] = null
                    view.release()
                },
                update = { view ->
                    viewRef[0] = view
                    view.setRamp(color, dark, alphaMidFraction, paintRamp)
                },
            )
        }
    }
}
