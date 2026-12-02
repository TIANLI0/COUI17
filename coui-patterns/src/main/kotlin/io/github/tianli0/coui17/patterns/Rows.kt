// Copyright 2026, COUI17 contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.tianli0.coui17.patterns

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.CapsuleOutlineShape
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.ExpandArrow
import io.github.suqi8.coui.kmp.basic.GradientStrokeStyle
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.MaterialStrokeParams
import io.github.suqi8.coui.kmp.basic.SpotLightDefaults
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.couiGlassSurface
import io.github.suqi8.coui.kmp.basic.couiTouchMotion
import io.github.suqi8.coui.kmp.basic.materialShadowEdge
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurBlendMode
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.squircle.isSquircleEnabled
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.COUIIndication

/**
 * Accessibility state words (expanded, collapsed) of collapsible rows. [COUI17Theme] provides them
 * from this module's string resources (English / 简体中文) unless an enclosing provider has already
 * set them; an app can still provide its own anywhere below the theme.
 */
val LocalExpandStateLabels = staticCompositionLocalOf { DefaultExpandStateLabels }

internal val DefaultExpandStateLabels = "expanded" to "collapsed"

/** Where a row sits inside a visually grouped card that spans several lazy-list items. */
enum class SegmentPosition { None, Single, First, Middle, Last }

/**
 * Card background for one segment of a group that spans several lazy-list items: each row stays
 * its own lazy item (so it can animate and recompose alone) while the rows read as one card.
 */
@Composable
fun Modifier.segment(position: SegmentPosition, radius: Dp = 16.dp, color: Color = COUITheme.colorScheme.surfaceContainer): Modifier {
    if (position == SegmentPosition.None) return this
    val shape = when (position) {
        SegmentPosition.Single -> SquircleShape(radius)
        SegmentPosition.First -> SquircleShape(topStart = radius, topEnd = radius, bottomEnd = 0.dp, bottomStart = 0.dp)
        SegmentPosition.Last -> SquircleShape(topStart = 0.dp, topEnd = 0.dp, bottomEnd = radius, bottomStart = radius)
        else -> RectangleShape
    }
    return this.clip(shape).background(color)
}

/** A small round status mark. Pair it with text: state is never colour alone. */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(CircleShape).background(color))
}

/**
 * A dense tappable row that expands something below it: a tinted squircle icon, a title, an
 * optional second line, a trailing slot and the COUI expand arrow. Denser than a list row (44dp);
 * for timelines and logs. Pair it with [ExpandBody].
 */
@Composable
fun CollapsibleRow(
    icon: ImageVector,
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    toggleLabel: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconTint: Color = COUITheme.colorScheme.onSurfaceSecondary,
    titleColor: Color = COUITheme.colorScheme.onSurface,
    titleMaxLines: Int = 1,
    subtitleMaxLines: Int = 1,
    showArrow: Boolean = true,
    /** Applied to the title text only (e.g. [shimmer] while what the row names is in progress). */
    titleModifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val labels = LocalExpandStateLabels.current
    val scheme = COUITheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val indication = remember(scheme.onSurface, scheme.primary) {
        COUIIndication(color = scheme.onSurface, focusOutline = scheme.primary, shape = RectangleShape)
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clickable(interactionSource = interaction, indication = indication, role = Role.Button, onClickLabel = toggleLabel, onClick = onToggle)
            .semantics { stateDescription = if (expanded) labels.first else labels.second }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(28.dp).clip(SquircleShape(10.dp)).background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = COUITheme.textStyles.body2, color = titleColor, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis, modifier = titleModifier)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = COUITheme.textStyles.footnote2, color = COUITheme.colorScheme.onSurfaceVariantSummary, maxLines = subtitleMaxLines, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.size(6.dp))
        trailing()
        if (showArrow) ExpandArrow(expanded = expanded, durationMillis = EXPAND_MS)
    }
}

/**
 * A COUI-Kit faithful header capsule (`ChipTab` / `TYPE_FRAMEWORK_CAPSULE_2` geometry, palette and
 * luminous rim): 32dp high smooth capsule with readability-boosted ColorOS 17 frosted material
 * (when floating over [LocalGlassBackdrop]) or COUI `CouiPresets` container fill, a runtime-shader
 * luminous edge (`MaterialShadowEdge` `FrameworkCapsule2`), soft ambient shadow, and COUI touch
 * motion for clickable action capsules.
 *
 * A state capsule ([dot] given) layers a clean semantic tint over the capsule surface so status
 * pills remain vivid and unmistakable in both day and night modes.
 */
@Composable
fun InfoChip(
    text: String,
    modifier: Modifier = Modifier,
    dot: Color? = null,
    color: Color = COUITheme.colorScheme.onSurfaceSecondary,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    /** Non-null when the chip floats over scrolling content (enables COUI frosted material, rim & shadow). */
    backdrop: Color? = null,
    /** Colour of an action capsule's icon. */
    accent: Color = COUITheme.colorScheme.primary,
    /**
     * A glyph of the caller's in place of [dot] / [icon] — an animated one, for a chip that says
     * something is running (an hourglass turning over). About 15dp, tinted by the caller.
     */
    leading: (@Composable () -> Unit)? = null,
    /** The state the chip names is work going on ("busy"): its label [shimmer]s. */
    working: Boolean = false,
) {
    val scheme = COUITheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val squircle = isSquircleEnabled()
    val shape = remember(squircle) { CapsuleOutlineShape(squircleEnabled = squircle) }
    // COUI-Kit CouiChipTabDefaults.contentColor: 0xE6000000 (day) / 0xE6FFFFFF (night).
    val label = when {
        dot != null || onClick != null -> if (dark) Color(0xE6FFFFFF) else Color(0xE6000000)
        else -> if (dark) Color(0xC7FFFFFF) else Color(0xB8000000)
    }
    // COUI-Kit CouiPresets container fill: crisp White (day) / #333333 (night).
    val baseFill = if (dark) Color(0xFF333333) else Color.White
    val semanticTint = dot?.copy(alpha = if (dark) 0.22f else 0.14f)
    val fallbackFill = semanticTint?.compositeOver(baseFill) ?: baseFill
    val fallbackRimColor = when {
        dot != null -> dot.copy(alpha = if (dark) 0.40f else 0.26f)
        dark -> Color.White.copy(alpha = 0.18f)
        else -> Color.Black.copy(alpha = 0.08f)
    }
    val glassBackdrop = if (backdrop != null) LocalGlassBackdrop.current else null
    // COUI-Kit CouiTopAppBarButtonDefaults.material readability-boosted dual-layer blend recipe.
    val blendLayers = remember(dark, semanticTint) {
        val base = if (dark) {
            listOf(
                BlendColorEntry(Color(0x80666666), BlurBlendMode.Overlay),
                BlendColorEntry(Color(0xD92B2B2E), BlurBlendMode.Luminosity),
            )
        } else {
            listOf(
                BlendColorEntry(Color(0xA3666666), BlurBlendMode.ColorDodge),
                BlendColorEntry(Color(0xD9FFFFFF), BlurBlendMode.Luminosity),
            )
        }
        if (semanticTint != null) base + BlendColorEntry(semanticTint) else base
    }
    val surfaceModifier = Modifier
        .couiGlassSurface(
            backdrop = glassBackdrop,
            shape = shape,
            containerColor = fallbackFill,
            fallback = Modifier.clip(shape).background(fallbackFill),
            blurRadius = 18f,
            blendColors = blendLayers,
        )
        .clip(shape)
        .materialShadowEdge(
            stroke = MaterialStrokeParams.frameworkCapsule2(dark),
            fallback = Modifier.border(0.5.dp, fallbackRimColor, shape),
            edgeStyle = GradientStrokeStyle.EDGE_STYLE_0,
        )
    val shadowModifier = if (backdrop != null) {
        // COUI-Kit CouiTopAppBarButtonDefaults.shadow: soft ambient lift.
        val shadow = remember(dark) {
            Shadow(
                radius = 10.dp,
                color = Color.Black,
                offset = DpOffset(0.dp, 3.dp),
                alpha = if (dark) 0.28f else 0.08f,
            )
        }
        Modifier.dropShadow(shape, shadow)
    } else {
        Modifier
    }
    val interaction = remember { MutableInteractionSource() }
    val rowModifier = if (onClick != null) {
        modifier
            .heightIn(min = 32.dp)
            .then(shadowModifier)
            .couiTouchMotion(
                surface = surfaceModifier,
                enabled = true,
                shape = shape,
                lightParams = SpotLightDefaults.capsuleParams2(dark),
                consumeDrag = false,
            )
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp)
    } else {
        modifier
            .heightIn(min = 32.dp)
            .then(shadowModifier)
            .then(surfaceModifier)
            .padding(horizontal = 12.dp)
    }
    val chipTextStyle = remember {
        androidx.compose.ui.text.TextStyle(
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }
    Row(rowModifier, verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            leading()
            Spacer(Modifier.size(6.dp))
        } else if (dot != null) {
            StatusDot(dot, size = 7.dp)
            Spacer(Modifier.size(6.dp))
        }
        if (leading == null && icon != null) {
            Icon(icon, contentDescription = null, tint = if (onClick != null) accent else label, modifier = Modifier.size(15.dp))
            Spacer(Modifier.size(6.dp))
        }
        Text(
            text,
            style = chipTextStyle,
            color = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.shimmer(working, ShimmerDefaults.sheen(label, fallbackFill)),
        )
    }
}

/** A quiet "icon + number" figure for a stats line (no outline, no fill). */
@Composable
fun StatFigure(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = COUITheme.colorScheme.onSurfaceVariantSummary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.size(4.dp))
        Text(text, style = COUITheme.textStyles.footnote1, color = COUITheme.colorScheme.onSurfaceVariantSummary, maxLines = 1)
    }
}

/** A right-aligned message bubble (the user's own turns), softly tinted with [color]. */
@Composable
fun ChatBubble(modifier: Modifier = Modifier, color: Color = COUITheme.colorScheme.primary, content: @Composable () -> Unit) {
    val dark = COUITheme.colorScheme.background.luminance() < 0.5f
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Spacer(Modifier.size(40.dp))
        Box(
            Modifier
                .widthIn(max = 560.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 6.dp))
                .background(color.copy(alpha = if (dark) 0.30f else 0.12f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) { content() }
    }
}

/** A squircle card with an accent border while [active]: something that needs the user (a request, a question). */
@Composable
fun AttentionCard(modifier: Modifier = Modifier, color: Color = COUITheme.colorScheme.primary, active: Boolean = true, content: @Composable () -> Unit) {
    val shape = SquircleShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(COUITheme.colorScheme.surfaceContainer)
            .then(if (active) Modifier.border(1.5.dp, color.copy(alpha = 0.85f), shape) else Modifier)
            .padding(14.dp),
    ) { content() }
}

/** A plain squircle card for one item of a timeline or feed (smaller radius and padding than a group card). */
@Composable
fun TimelineCard(modifier: Modifier = Modifier, border: Color? = null, padding: Dp = 12.dp, content: @Composable () -> Unit) {
    val shape = SquircleShape(18.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(COUITheme.colorScheme.surfaceContainer)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .padding(padding),
    ) { content() }
}

/**
 * The actions that end a step of a flow (onboarding, pairing), as the COUI17 button bar draws
 * them: two 44dp capsules side by side, the step's own action filled and on the right. A long or
 * destructive way out is a link under the filled button instead ([secondaryAsLink]).
 */
@Composable
fun StepButtons(
    primary: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    primaryEnabled: Boolean = true,
    primaryTag: String? = null,
    secondary: String? = null,
    onSecondary: () -> Unit = {},
    secondaryAsLink: Boolean = false,
    linkColor: Color = COUITheme.colorScheme.error,
) {
    val tag = if (primaryTag != null) Modifier.testTag(primaryTag) else Modifier
    val colors = ButtonDefaults.buttonColorsPrimary()
    if (secondary == null || secondaryAsLink) {
        Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = onPrimary, enabled = primaryEnabled, modifier = Modifier.fillMaxWidth().then(tag), colors = colors) {
                Text(primary, color = if (primaryEnabled) colors.contentColor else colors.disabledContentColor)
            }
            if (secondary != null) {
                Spacer(Modifier.size(4.dp))
                LinkButton(secondary, onSecondary, color = linkColor)
            }
        }
        return
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(text = secondary, onClick = onSecondary, modifier = Modifier.weight(1f))
        Button(onClick = onPrimary, enabled = primaryEnabled, modifier = Modifier.weight(1f).then(tag), colors = colors) {
            Text(primary, color = if (primaryEnabled) colors.contentColor else colors.disabledContentColor, maxLines = 1)
        }
    }
}

/**
 * A switch row whose toggle is asynchronous (e.g. asks for confirmation or runs a remote command):
 * while [loading] is true, the switch thumb shows COUI's spinning loading indicator and the row
 * ignores taps without greying out unrelated rows (COUI-Kit `Switch` loading spec).
 */
@Composable
fun AsyncSwitchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingDescription: String? = null,
    cardListPosition: CardListPosition = CardListPosition.None,
) {
    val interactive = enabled && !loading
    val liveSemantics = if (loading && !loadingDescription.isNullOrBlank()) {
        Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = loadingDescription
        }
    } else {
        Modifier
    }
    BasicComponent(
        modifier = modifier.then(liveSemantics),
        title = title,
        summary = summary,
        cardListPosition = cardListPosition,
        enabled = enabled,
        role = Role.Switch,
        onClick = { if (interactive) onCheckedChange(!checked) },
        endActions = {
            Switch(
                checked = checked,
                onCheckedChange = if (interactive) onCheckedChange else null,
                enabled = enabled,
                isLoading = loading,
            )
        },
    )
}
