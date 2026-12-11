// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.effect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.suqi8.coui.kmp.kit.backdrop.CouiBackdrop
import io.github.suqi8.coui.kmp.kit.shape.CouiCapsuleShape
import io.github.suqi8.coui.kmp.shader.RuntimeShader
import io.github.suqi8.coui.kmp.shader.asBrush
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

internal const val FloatingShadowOutsetPx = 150f
private const val ShadowOutsetPx = FloatingShadowOutsetPx

internal data class CouiFloatingMaterial(
    val firstColor: Color,
    val firstBlendMode: BlendMode,
    val secondColor: Color,
    val edgeAlpha: Float,
    val innerGlowAlpha: Float,
    val secondBlendMode: BlendMode = BlendMode.Luminosity,
    val blurRadius: Float = 25f,
    val strokeType: Int = 1,
    val index: Int = 2,
    val extension: Int = 0,
    val lightColor: Color = Color.White,
    val themeTint: Color = Color.Transparent,
    val edgeWidthDp: Float = 2.5f,
    val innerGlowScale: Float = 1f,
)

/** Lengths are in pixels; lightZ = 0 preserves the native renderer default height, and smoothCorner selects the toolbar fullsmooth outline. */
internal data class CouiFloatingShadow(
    val elevation: Float,
    val color: Color,
    val lightY: Float,
    val lightZ: Float,
    val lightRadius: Float,
    val causticColor: Color,
    val layout: Rect,
    val sdf: Float,
    val power: Float = 0.6f,
    val powerMix: Float = 0.6f,
    val speed: Float = 18f,
    val smoothCorner: Boolean = false,
)

/** Validates runtime shader compilation at creation time; callers are responsible for handling failures rather than swallowing them during draw. */
internal class CouiFloatingRenderer private constructor(internal val surfaceCount: Int) {
    constructor() : this(3)

    internal val standalone = surfaceCount == 1
    internal val shaders = if (standalone) {
        listOf(RuntimeShader(couiFloatingStandaloneShader()))
    } else {
        listOf(RuntimeShader(couiFloatingShader()), RuntimeShader(couiFloatingShader()))
    }
    internal val standaloneShader: RuntimeShader = if (standalone) {
        shaders[0]
    } else {
        RuntimeShader(couiFloatingStandaloneShader())
    }
    internal val causticShaders = List(surfaceCount) { RuntimeShader(CouiCausticShader) }
    internal val directCausticShaders = List(surfaceCount) { RuntimeShader(CouiCausticDirectShader) }
    internal val shadowRenderer = CouiShadowRenderer(surfaceCount)
    internal val destinationEffect: RenderEffect = RuntimeShader(
        "uniform shader image; half4 main(float2 p) { return image.eval(p); }",
    ).asComposeRenderEffect("image")

    companion object {
        fun standalone(): CouiFloatingRenderer = CouiFloatingRenderer(1)

        /** Dual-subject chain for search field and cancel action; does not allocate a third layout or content node. */
        fun pair(): CouiFloatingRenderer = CouiFloatingRenderer(2)
    }
}

/**
 * Single-subject base shader; does not bind to a bottom bar or allocate metaball resources.
 * When [foregroundComposition] is true, material and glow emit foreground only; sharing a backdrop
 * requires the source to cover an opaque SDR page.
 * [beforeContent] composites directly onto the target after material and before content; it receives
 * the cached content clip path which callers must not mutate.
 * Callback coordinates remain local to this node, with transforms and clipping provided by the caller.
 * [renderer], [contentLayer], and the returned [Modifier] are bound to one draw node and must not be reused across nodes.
 */
@Composable
internal fun Modifier.couiFloatingSurface(
    backdrop: CouiBackdrop?,
    renderer: CouiFloatingRenderer,
    material: CouiFloatingMaterial,
    shadow: CouiFloatingShadow,
    shape: Shape,
    contentLayer: GraphicsLayer,
    contourGlowEnabled: Boolean,
    foregroundComposition: Boolean = false,
    beforeContent: (DrawScope.(Path) -> Unit)? = null,
    sampleDrawnSurfaces: Boolean = false,
    surface: () -> CouiFloatingSurface,
): Modifier = couiFloatingSurface(
    backdrop = backdrop,
    renderer = renderer,
    material = material,
    shadow = shadow,
    shape = shape,
    contentLayer = contentLayer,
    contourGlowEnabled = contourGlowEnabled,
    foregroundComposition = foregroundComposition,
    beforeContent = beforeContent,
    useMenuLightEdge = false,
    sampleDrawnSurfaces = sampleDrawnSurfaces,
    surface = surface,
)

@Composable
internal fun Modifier.couiFloatingSurface(
    backdrop: CouiBackdrop?,
    renderer: CouiFloatingRenderer,
    material: CouiFloatingMaterial,
    shadow: CouiFloatingShadow,
    shape: Shape,
    contentLayer: GraphicsLayer,
    contourGlowEnabled: Boolean,
    foregroundComposition: Boolean,
    beforeContent: (DrawScope.(Path) -> Unit)?,
    useMenuLightEdge: Boolean,
    sampleDrawnSurfaces: Boolean = false,
    surface: () -> CouiFloatingSurface,
): Modifier {
    require(renderer.standalone)
    return floatingSurfaces(
        backdrop,
        renderer,
        listOf(material),
        listOf(shadow),
        listOf(shape),
        listOf(contentLayer),
        contourGlowEnabled,
        foregroundComposition,
        useMenuLightEdge = useMenuLightEdge,
        sampleDrawnSurfaces = sampleDrawnSurfaces,
        beforeContent = beforeContent?.let { draw -> { _, path -> draw(path) } },
    ) { listOf(surface()) }
}

/** Z-sorts three subjects within one node, preserving host child order for ties; menu uses index 1 and side attachments use index 2. */
@Composable
internal fun Modifier.couiFloatingSurfaces(
    backdrop: CouiBackdrop,
    renderer: CouiFloatingRenderer,
    materials: List<CouiFloatingMaterial>,
    shadows: List<CouiFloatingShadow>,
    shapes: List<Shape>,
    contentLayers: List<GraphicsLayer>,
    contourGlowEnabled: Boolean,
    surfaces: () -> List<CouiFloatingSurface>,
): Modifier {
    require(renderer.surfaceCount == 3)
    require(materials.size == 3 && shadows.size == 3 && shapes.size == 3 && contentLayers.size == 3)
    require(materials.map { it.index }.sorted() == listOf(1, 2, 2))
    return floatingSurfaces(backdrop, renderer, materials, shadows, shapes, contentLayers, contourGlowEnabled, surfaces = surfaces)
}

/** Dual-subject sampling, metaball merging, and lighting; order must match material.index 1 and 2 respectively. */
@Composable
internal fun Modifier.couiFloatingPair(
    backdrop: CouiBackdrop,
    renderer: CouiFloatingRenderer,
    materials: List<CouiFloatingMaterial>,
    shadows: List<CouiFloatingShadow>,
    shapes: List<Shape>,
    contentLayers: List<GraphicsLayer>,
    contourGlowEnabled: Boolean,
    beforeContent: (DrawScope.(Int, Path) -> Unit)? = null,
    drawOrder: List<Int> = listOf(0, 1),
    foregroundComposition: Boolean = false,
    animating: Boolean = false,
    surfaces: () -> List<CouiFloatingSurface>,
): Modifier {
    require(renderer.surfaceCount == 2)
    require(materials.size == 2 && shadows.size == 2 && shapes.size == 2 && contentLayers.size == 2)
    require(materials.map { it.index } == listOf(1, 2))
    require(drawOrder.sorted() == listOf(0, 1))
    return floatingSurfaces(
        backdrop, renderer, materials, shadows, shapes, contentLayers, contourGlowEnabled,
        foregroundComposition = foregroundComposition,
        animating = animating,
        beforeContent = beforeContent, drawOrder = drawOrder, surfaces = surfaces,
    )
}

@Composable
private fun Modifier.floatingSurfaces(
    backdrop: CouiBackdrop?,
    renderer: CouiFloatingRenderer,
    materials: List<CouiFloatingMaterial>,
    shadows: List<CouiFloatingShadow>,
    shapes: List<Shape>,
    contentLayers: List<GraphicsLayer>,
    contourGlowEnabled: Boolean,
    foregroundComposition: Boolean = false,
    useMenuLightEdge: Boolean = false,
    sampleDrawnSurfaces: Boolean = false,
    animating: Boolean = false,
    beforeContent: (DrawScope.(Int, Path) -> Unit)? = null,
    drawOrder: List<Int>? = null,
    surfaces: () -> List<CouiFloatingSurface>,
): Modifier {
    val recordingDensity = LocalDensity.current
    val density = recordingDensity.density
    val windowSize = LocalWindowInfo.current.containerSize
    val renderEffectSupported = isKitSurfaceSupported() && isKitRenderEffectSupported()
    val shadowLayers = List(renderer.surfaceCount) { rememberGraphicsLayer() }
    val shadowRecordKeys = remember(renderer) { arrayOfNulls<ShadowRecordKey>(renderer.surfaceCount) }
    val causticLayers = List(renderer.surfaceCount) { rememberGraphicsLayer() }
    val materialLayers = List(renderer.surfaceCount) { rememberGraphicsLayer() }
    val materialBlurLayers = List(renderer.surfaceCount) { rememberGraphicsLayer() }
    val resolvedForegroundComposition = foregroundComposition || backdrop == null || !backdrop.hasContent
    // Capsule outline depends only on pixel size; retain only the active outline per slot without accumulating animation history.
    val capsuleOutlines = remember(renderer) {
        arrayOfNulls<Pair<Size, Outline>>(renderer.surfaceCount)
    }
    val materialInputs = remember(materials, renderEffectSupported) {
        if (!renderEffectSupported) {
            emptyList()
        } else {
            materials.map { material ->
                createFloatingMaterialInputEffect(
                    blurRadius = material.blurRadius,
                    firstColor = material.firstColor,
                    firstBlendMode = material.firstBlendMode,
                    secondColor = material.secondColor,
                    secondBlendMode = material.secondBlendMode,
                )
            }
        }
    }
    // On Android API 31+ where RenderEffect has no Skia ImageFilter.makeMatrixTransform, downscale
    // large Mirror blurs into a 0.5x/0.25x offscreen GraphicsLayer before upscaling into the
    // full-resolution rim/glow RuntimeShader — matching Skiko's downscale bands while keeping the
    // pill contour and specular edge razor-sharp.
    val downscaledMaterialInputs = remember(materials, renderEffectSupported) {
        if (!renderEffectSupported || !useDownscaledFloatingMaterialInputLayer) {
            emptyList()
        } else {
            materials.map { material ->
                val sigma = if (material.blurRadius > 0f) material.blurRadius * 0.57735f + 0.5f else 0f
                if (sigma < 8f) {
                    null
                } else {
                    val scale = if (sigma >= 12f) 0.25f else 0.5f
                    val scaledRadius = ((sigma * scale - 0.5f) / 0.57735f).coerceAtLeast(0.5f)
                    DownscaledMaterialInput(
                        scale = scale,
                        effect = createFloatingMaterialInputEffect(
                            blurRadius = scaledRadius,
                            firstColor = material.firstColor,
                            firstBlendMode = material.firstBlendMode,
                            secondColor = material.secondColor,
                            secondBlendMode = material.secondBlendMode,
                        ),
                    )
                }
            }
        }
    }
    val causticInputs = remember(materials, renderEffectSupported) {
        if (!renderEffectSupported) {
            emptyList()
        } else {
            materials.map { material ->
                if (material.blurRadius <= 0f) {
                    null
                } else {
                    createBlurRenderEffect(material.blurRadius, material.blurRadius, TileMode.Mirror)
                }
            }
        }
    }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    return onGloballyPositioned { coordinates = it }.drawWithCache {
        val target = coordinates
        val nodes = surfaces()
        require(nodes.size == renderer.surfaceCount)
        if (renderEffectSupported &&
            target?.isAttached == true && size.width > 0f && size.height > 0f &&
            nodes.any { it.visible && it.bounds.width > 0f && it.bounds.height > 0f } &&
            nodes.all { !it.visible || (it.bounds.width > 0f && it.bounds.height > 0f) }
        ) {
            val viewport = target.localBoundingBoxOf(target.findRootCoordinates(), false)
            val commands = mutableListOf<GraphicsLayer>()
            val patches = mutableListOf<FloatingPatch>()
            val directCaustics = mutableListOf<DirectCausticPatch>()
            fun appendPatch(
                layer: GraphicsLayer,
                crop: Rect,
                blendMode: BlendMode = BlendMode.Src,
                includePrefix: Boolean = true,
                downscaledBlurLayer: GraphicsLayer? = null,
                downscaledBlurScale: Float = 1f,
                effect: (Rect) -> RenderEffect,
            ) {
                val clipped = crop.intersect(viewport)
                if (clipped.width <= 0f || clipped.height <= 0f) return
                val bounds = Rect(floor(clipped.left), floor(clipped.top), ceil(clipped.right), ceil(clipped.bottom))
                layer.topLeft = IntOffset(bounds.left.toInt(), bounds.top.toInt())
                // Explicitly update the rectangular outline to bounds.size so SkiaGraphicsLayer
                // never reuses a stale 0x0 or prior-size cached internalOutline when clip = true.
                layer.setRectOutline(Offset.Zero, bounds.size)
                layer.clip = true
                // Full patch uses Src; separated transparent foreground only uses SrcOver.
                layer.blendMode = blendMode
                layer.renderEffect = effect(bounds)
                patches.add(
                    FloatingPatch(
                        layer = layer,
                        bounds = bounds,
                        prefix = if (includePrefix) commands.toList() else emptyList(),
                        downscaledBlurLayer = downscaledBlurLayer,
                        downscaledBlurScale = downscaledBlurScale,
                    ),
                )
                commands.add(layer)
            }
            val outlines = nodes.mapIndexed { index, node ->
                if (!node.visible || node.bounds.width <= 0f || node.bounds.height <= 0f) {
                    capsuleOutlines[index] = null
                    Outline.Rectangle(Rect.Zero)
                } else {
                    val shape = shapes[index]
                    val outlineSize = node.bounds.size
                    if (shape === CouiCapsuleShape) {
                        val cached = capsuleOutlines[index]
                        if (cached?.first == outlineSize) {
                            cached.second
                        } else {
                            shape.createOutline(outlineSize, layoutDirection, this).also {
                                capsuleOutlines[index] = outlineSize to it
                            }
                        }
                    } else {
                        capsuleOutlines[index] = null
                        shape.createOutline(outlineSize, layoutDirection, this)
                    }
                }
            }
            val beforeClips = if (beforeContent != null) {
                outlines.map { outline ->
                    if (outline is Outline.Generic) outline.path else Path().apply { addOutline(outline) }
                }
            } else {
                emptyList()
            }
            // Calibrate default light Z against PJZ110 renderer defaults and display dimensions.
            val defaultLightZ = 500f * density * (
                2f + min(windowSize.width, windowSize.height) /
                    (450f * density)
                ) / 3f
            val windowOrigin = target.localToWindow(Offset.Zero)
            nodes.forEachIndexed { index, node ->
                if (!node.visible) return@forEachIndexed
                contentLayers[index].apply {
                    translationX = node.bounds.left
                    translationY = node.bounds.top
                    scaleX = node.scaleX
                    scaleY = node.scaleY
                    alpha = node.alpha
                }
                shadowLayers[index].apply {
                    translationX = node.bounds.center.x - node.bounds.width * node.scaleX * 0.5f - ShadowOutsetPx
                    translationY = node.bounds.center.y - node.bounds.height * node.scaleY * 0.5f - ShadowOutsetPx
                    scaleX = 1f
                    scaleY = 1f
                    alpha = 1f
                    clip = false
                    // Avoid offscreen compositing cropped to subject bounds when alpha < 1 so outer penumbra stays unclipped.
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
                contentLayers[index].setOutline(outlines[index])
                contentLayers[index].clip = true
            }
            val skipHeavyEffectsDuringMotion = preferFastAnimatingFloatingSurfaces && animating
            floatingDrawGroups(shadows.map { it.elevation }).forEach { indices ->
                val visible = indices.filter { nodes[it].visible }
                val group = if (drawOrder == null) visible else visible.sortedBy { drawOrder.indexOf(it) }
                if (!skipHeavyEffectsDuringMotion) {
                    group.forEach { index ->
                        val shadow = shadows[index]
                        if (shadow.elevation > 0f && shadow.color.alpha > 0.001f) {
                            commands.add(shadowLayers[index])
                        }
                        // In foreground composition, the shader strictly emits transparent below this threshold, so skip recording and caustic layer.
                        // Full destination mode must still backfill and cannot take this shortcut.
                        if (contourGlowEnabled && (
                                !resolvedForegroundComposition ||
                                    shadow.causticColor.alpha * nodes[index].alpha > 0.001f
                                )
                        ) {
                            val node = nodes[index]
                            val optical = Rect(
                                shadow.layout.left,
                                shadow.layout.top,
                                node.bounds.width + shadow.layout.right,
                                node.bounds.height + shadow.layout.bottom,
                            )
                            if (resolvedForegroundComposition) {
                                val clipped = node.mapRect(optical).intersect(viewport)
                                if (clipped.width > 0f && clipped.height > 0f) {
                                    val bounds = Rect(floor(clipped.left), floor(clipped.top), ceil(clipped.right), ceil(clipped.bottom))
                                    val layer = causticLayers[index]
                                    layer.topLeft = IntOffset(bounds.left.toInt(), bounds.top.toInt())
                                    layer.setRectOutline(Offset.Zero, bounds.size)
                                    layer.clip = true
                                    layer.blendMode = BlendMode.SrcOver
                                    layer.renderEffect = null
                                    val shader = renderer.directCausticShaders[index].apply {
                                        setFloatUniform("u_offset", bounds.left - node.bounds.left, bounds.top - node.bounds.top)
                                        setFloatUniform("u_invScale", 1f / node.scaleX, 1f / node.scaleY)
                                        setFloatUniform(
                                            "u_commonArray",
                                            floatArrayOf(
                                                0f, 0f, 0f, 0f, node.bounds.width,
                                                node.bounds.height, node.resolvedCornerRadius, 0f, 0f, 0f, 0f, 0f,
                                            ),
                                        )
                                        setFloatUniform(
                                            "u_pyrolysisArray",
                                            floatArrayOf(
                                                shadow.causticColor.red, shadow.causticColor.green,
                                                shadow.causticColor.blue, shadow.causticColor.alpha * node.alpha, shadow.layout.left, shadow.layout.top,
                                                shadow.layout.right, shadow.layout.bottom, shadow.sdf, shadow.power, shadow.powerMix,
                                                shadow.speed, 0.45f, 0.6f,
                                            ),
                                        )
                                    }
                                    directCaustics.add(DirectCausticPatch(layer, bounds, shader.asBrush()))
                                    commands.add(layer)
                                }
                            } else {
                                // Toolbar skips destination backfill; default path retains full destination instead of PLUS contribution.
                                appendPatch(
                                    causticLayers[index],
                                    node.mapRect(optical),
                                    blendMode = if (resolvedForegroundComposition) BlendMode.SrcOver else BlendMode.Src,
                                ) { bounds ->
                                    renderer.causticShaders[index].apply {
                                        setIntUniform("u_foregroundComposition", if (resolvedForegroundComposition) 1 else 0)
                                        setFloatUniform("u_offset", bounds.left - node.bounds.left, bounds.top - node.bounds.top)
                                        setFloatUniform("u_invScale", 1f / node.scaleX, 1f / node.scaleY)
                                        setFloatUniform(
                                            "u_commonArray",
                                            floatArrayOf(
                                                0f, 0f, 0f, 0f, node.bounds.width,
                                                node.bounds.height, node.resolvedCornerRadius, 0f, 0f, 0f, 0f, 0f,
                                            ),
                                        )
                                        setFloatUniform(
                                            "u_pyrolysisArray",
                                            floatArrayOf(
                                                shadow.causticColor.red, shadow.causticColor.green,
                                                shadow.causticColor.blue, shadow.causticColor.alpha * node.alpha, shadow.layout.left, shadow.layout.top,
                                                shadow.layout.right, shadow.layout.bottom, shadow.sdf, shadow.power, shadow.powerMix,
                                                shadow.speed, 0.45f, 0.6f,
                                            ),
                                        )
                                    }.let { shader ->
                                        val effect = shader.asComposeRenderEffect("u_originShader")
                                        val blurInput = if (resolvedForegroundComposition) causticInputs[index] else null
                                        if (blurInput != null) createChainRenderEffect(effect, blurInput) else effect
                                    }
                                }
                            }
                        }
                    }
                }
                group.forEach { index ->
                    val node = nodes[index]
                    val material = materials[index]
                    val downscaledInput = if (resolvedForegroundComposition) downscaledMaterialInputs.getOrNull(index) else null
                    val blurLayerForPatch = if (downscaledInput != null) {
                        materialBlurLayers[index].apply {
                            compositingStrategy = CompositingStrategy.Offscreen
                            renderEffect = downscaledInput.effect
                        }
                    } else {
                        null
                    }
                    appendPatch(
                        materialLayers[index],
                        node.materialRect(material.extension),
                        blendMode = if (resolvedForegroundComposition) BlendMode.SrcOver else BlendMode.Src,
                        includePrefix = !resolvedForegroundComposition || sampleDrawnSurfaces,
                        downscaledBlurLayer = blurLayerForPatch,
                        downscaledBlurScale = downscaledInput?.scale ?: 1f,
                    ) { bounds ->
                        val height = bounds.height
                        val origin = bounds.topLeft
                        val ball = node.ball(height, origin)
                        val common = floatArrayOf(
                            bounds.width * 0.5f, height * 0.5f, ball[0], ball[1], ball[2],
                            ball[3], ball[4], ball[5], ball[6], ball[7], height, 0f,
                        )
                        val shader: RuntimeShader
                        if (renderer.standalone) {
                            shader = renderer.standaloneShader
                            shader.setFloatUniform("u_size", bounds.width, height)
                            shader.setFloatUniform("u_alpha", node.alpha)
                            shader.setFloatUniform("uUseMenuLightEdge", if (useMenuLightEdge) 1f else 0f)
                            shader.setFloatUniform("u_commonArray", common)
                            shader.setFloatUniform("u_baseShapeCtxArray", floatingShapeContext(ball[2], ball[3], ball[5], ball[4]))
                        } else {
                            val activeBalls = floatingBallSlots(index, materials.map { it.index }).map { slot ->
                                if (nodes[slot].visible) nodes[slot].ball(height, origin) else FloatArray(8)
                            }
                            // Native shader influence capacity is 3; unregistered slots stay zero without creating draw or content nodes.
                            val balls = List(3) { slot -> activeBalls.getOrNull(slot) ?: FloatArray(8) }
                            val pre12 = floatingPair(balls[0], balls[1], 4f * density)
                            val pre13 = floatingPair(balls[0], balls[2], 4f * density)
                            val pre23 = floatingPair(balls[1], balls[2], 4f * density)
                            val metaballActive =
                                pre12[20] > 1e-6f || pre12[18] > 0f ||
                                    pre13[20] > 1e-6f || pre13[18] > 0f ||
                                    pre23[20] > 1e-6f || pre23[18] > 0f
                            if (!metaballActive) {
                                // When every neighbour sits beyond fusion range, the standalone shader
                                // produces mathematically identical pixels without 3-ball SDF/blendPair ALU.
                                shader = renderer.standaloneShader
                                shader.setFloatUniform("u_size", bounds.width, height)
                                shader.setFloatUniform("u_alpha", node.alpha)
                                shader.setFloatUniform("uUseMenuLightEdge", if (useMenuLightEdge) 1f else 0f)
                                shader.setFloatUniform("u_commonArray", common)
                                shader.setFloatUniform("u_baseShapeCtxArray", floatingShapeContext(ball[2], ball[3], ball[5], ball[4]))
                            } else {
                                shader = renderer.shaders[material.index - 1]
                                shader.setFloatUniform("u_size", bounds.width, height)
                                shader.setFloatUniform("u_alpha", node.alpha)
                                shader.setFloatUniform("uUseMenuLightEdge", if (useMenuLightEdge) 1f else 0f)
                                shader.setFloatUniform("u_commonArray", common)
                                shader.setFloatUniform("u_materialIndex", material.index.toFloat())
                                balls.forEachIndexed { i, linked ->
                                    shader.setFloatUniform("u_ball${i + 1}Array", linked)
                                    shader.setFloatUniform("u_ball${i + 1}ShapeCtxArray", floatingShapeContext(linked[2], linked[3], linked[5], linked[4]))
                                }
                                shader.setFloatUniform("u_preCmpArray12", pre12)
                                shader.setFloatUniform("u_preCmpArray13", pre13)
                                shader.setFloatUniform("u_preCmpArray23", pre23)
                            }
                        }
                        val edge = floatingEdge(
                            ball,
                            material.edgeWidthDp * density,
                            if (contourGlowEnabled) material.edgeAlpha else 0f,
                            material.strokeType,
                        )
                        val glow = floatingInnerGlow(
                            ball,
                            if (contourGlowEnabled) material.innerGlowAlpha else 0f,
                            material.strokeType,
                            material.innerGlowScale,
                        )
                        for (parameters in listOf(edge, glow)) {
                            parameters[0] = material.lightColor.red
                            parameters[1] = material.lightColor.green
                            parameters[2] = material.lightColor.blue
                        }
                        shader.setFloatUniform("u_edgeArray", edge)
                        shader.setFloatUniform("u_shadowArray", glow)
                        shader.setFloatUniform("u_shadowShapeCtxArray", floatingShadowShapeContext(ball, glow))
                        shader.setColorUniform("u_color", Color.Transparent)
                        shader.setColorUniform("u_themeTint", material.themeTint)
                        val shaderEffect = shader.asComposeRenderEffect("u_originShader")
                        val effect = if (downscaledInput != null) {
                            shaderEffect
                        } else {
                            createChainRenderEffect(shaderEffect, materialInputs[index])
                        }
                        // Separate material foreground from full background so the material patch margin does not overwrite destination.
                        // shortcut: sampling source excludes sibling foregrounds; strict overlap lighting would require full destination order.
                        if (resolvedForegroundComposition) {
                            effect
                        } else {
                            createBlendModeRenderEffect(renderer.destinationEffect, effect, BlendMode.SrcOver)
                        }
                    }
                    commands.add(contentLayers[index])
                }
            }
            val drawCommands = commands.toList()
            val directCausticRecorded = BooleanArray(directCaustics.size)
            onDrawWithContent {
                // Children only record transparent foreground; final output follows shadow/caustic -> material/content Z grouping.
                drawContent()
                if (!skipHeavyEffectsDuringMotion) {
                    shadowLayers.forEachIndexed { index, layer ->
                        if (!nodes[index].visible) return@forEachIndexed
                        val shadow = shadows[index]
                        if (shadow.elevation <= 0f || shadow.color.alpha <= 0.001f) return@forEachIndexed
                        val bounds = nodes[index].bounds
                        val node = nodes[index]
                        val resolvedLightZ = if (shadow.lightZ > 0f) shadow.lightZ else defaultLightZ
                        val winX = windowOrigin.x + (node.bounds.center.x - node.bounds.width * node.scaleX * 0.5f)
                        val winY = windowOrigin.y + (node.bounds.center.y - node.bounds.height * node.scaleY * 0.5f)
                        val quantizedWinX = floor(winX / 8f) * 8f
                        val quantizedWinY = floor(winY / 8f) * 8f
                        val recordKey = ShadowRecordKey(
                            width = bounds.width,
                            height = bounds.height,
                            scaleX = node.scaleX,
                            scaleY = node.scaleY,
                            windowX = quantizedWinX,
                            windowY = quantizedWinY,
                            alpha = node.alpha,
                            colorArgb = shadow.color.toArgb(),
                            elevation = shadow.elevation,
                            lightY = shadow.lightY,
                            lightZ = resolvedLightZ,
                            lightRadius = shadow.lightRadius,
                            cornerRadius = node.resolvedCornerRadius,
                            smoothCorner = shadow.smoothCorner,
                        )
                        if (shadowRecordKeys[index] == recordKey) return@forEachIndexed
                        shadowRecordKeys[index] = recordKey
                        val recordSize = IntSize(
                            ceil(bounds.width * node.scaleX + ShadowOutsetPx * 2f).toInt().coerceAtLeast(1),
                            ceil(bounds.height * node.scaleY + ShadowOutsetPx * 2f).toInt().coerceAtLeast(1),
                        )
                        // Pure shadow does not invoke drawContent; explicit density avoids cyclic proxy delegation.
                        layer.record(density = recordingDensity, layoutDirection = layoutDirection, size = recordSize) {
                            drawIntoCanvas { canvas ->
                                canvas.translate(ShadowOutsetPx, ShadowOutsetPx)
                                val roundedRect = node.cornerRadius != null &&
                                    node.resolvedCornerRadius < min(bounds.width, bounds.height) * 0.5f
                                renderer.shadowRenderer.draw(
                                    canvas, index, bounds.width, bounds.height,
                                    node.scaleX, node.scaleY,
                                    winX, winY,
                                    node.alpha, shadow.color.toArgb(),
                                    shadow.elevation, shadow.lightY,
                                    resolvedLightZ,
                                    shadow.lightRadius,
                                    if (roundedRect) {
                                        CouiShadowOutline.RoundRect
                                    } else if (shadow.smoothCorner) {
                                        CouiShadowOutline.SmoothCapsule
                                    } else {
                                        CouiShadowOutline.Oval
                                    },
                                    radius = node.resolvedCornerRadius, clipping = !roundedRect,
                                )
                            }
                        }
                    }
                }
                directCaustics.forEachIndexed { idx, patch ->
                    if (!directCausticRecorded[idx]) {
                        directCausticRecorded[idx] = true
                        patch.layer.record(size = IntSize(patch.bounds.width.toInt(), patch.bounds.height.toInt())) {
                            drawRect(brush = patch.brush)
                        }
                    }
                }
                patches.forEach { patch ->
                    val downscaledBlur = patch.downscaledBlurLayer
                    if (downscaledBlur != null && patch.downscaledBlurScale < 1f) {
                        val blurW = ceil(patch.bounds.width * patch.downscaledBlurScale).toInt().coerceAtLeast(1)
                        val blurH = ceil(patch.bounds.height * patch.downscaledBlurScale).toInt().coerceAtLeast(1)
                        val sx = blurW / patch.bounds.width
                        val sy = blurH / patch.bounds.height
                        downscaledBlur.setRectOutline(Offset.Zero, Size(blurW.toFloat(), blurH.toFloat()))
                        downscaledBlur.clip = true
                        downscaledBlur.record(size = IntSize(blurW, blurH)) {
                            scale(sx, sy, Offset.Zero) {
                                translate(-patch.bounds.left, -patch.bounds.top) {
                                    if (backdrop != null && backdrop.hasContent) {
                                        backdrop.draw(this, target)
                                    }
                                    patch.prefix.forEach { drawLayer(it) }
                                }
                            }
                        }
                        patch.layer.record(size = IntSize(patch.bounds.width.toInt(), patch.bounds.height.toInt())) {
                            scale(1f / sx, 1f / sy, Offset.Zero) {
                                drawLayer(downscaledBlur)
                            }
                        }
                    } else {
                        patch.layer.record(size = IntSize(patch.bounds.width.toInt(), patch.bounds.height.toInt())) {
                            translate(-patch.bounds.left, -patch.bounds.top) {
                                if (backdrop != null && backdrop.hasContent) {
                                    backdrop.draw(this, target)
                                }
                                patch.prefix.forEach { drawLayer(it) }
                            }
                        }
                    }
                }
                drawCommands.forEach { layer ->
                    if (beforeContent != null) {
                        val index = contentLayers.indexOf(layer)
                        if (index >= 0) beforeContent.invoke(this, index, beforeClips[index])
                    }
                    drawLayer(layer)
                }
            }
        } else {
            onDrawWithContent {
                drawContent()
                // Children record into contentLayers whenever renderEffectSupported is true, so draw
                // them even on the initial pass before coordinates/bounds settle to avoid a 1-frame drop.
                if (renderEffectSupported) {
                    nodes.forEachIndexed { index, node ->
                        if (node.visible) {
                            val layer = contentLayers[index]
                            if (layer.size.width > 0 && layer.size.height > 0) {
                                drawLayer(layer)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class FloatingPatch(
    val layer: GraphicsLayer,
    val bounds: Rect,
    val prefix: List<GraphicsLayer>,
    val downscaledBlurLayer: GraphicsLayer? = null,
    val downscaledBlurScale: Float = 1f,
)

private data class DownscaledMaterialInput(
    val scale: Float,
    val effect: RenderEffect,
)

private data class DirectCausticPatch(
    val layer: GraphicsLayer,
    val bounds: Rect,
    val brush: androidx.compose.ui.graphics.Brush,
)

private data class ShadowRecordKey(
    val width: Float,
    val height: Float,
    val scaleX: Float,
    val scaleY: Float,
    val windowX: Float,
    val windowY: Float,
    val alpha: Float,
    val colorArgb: Int,
    val elevation: Float,
    val lightY: Float,
    val lightZ: Float,
    val lightRadius: Float,
    val cornerRadius: Float,
    val smoothCorner: Boolean,
)

private fun GraphicsLayer.setOutline(outline: Outline) {
    when (outline) {
        is Outline.Rectangle -> setRectOutline(outline.rect.topLeft, outline.rect.size)
        is Outline.Rounded -> setPathOutline(Path().apply { addRoundRect(outline.roundRect) })
        is Outline.Generic -> setPathOutline(outline.path)
    }
}
