// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.kit.picker.CouiWheelColors
import io.github.suqi8.coui.kmp.kit.picker.WheelPicker
import io.github.suqi8.coui.kmp.kit.picker.couiPickerSelectionLines
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.CouiVibrateLevel
import io.github.suqi8.coui.kmp.utils.rememberCouiPickerClick
import io.github.suqi8.coui.kmp.utils.rememberCouiPickerHaptic
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * A [NumberPicker] component with COUI style.
 *
 * A vertical scroll picker that displays a range of numbers with the selected value centered.
 * The centered item is enlarged and highlighted; items transition to the normal size and
 * color within half an item of the center, matching the COUI picker.
 *
 * The scroll model mirrors `COUINumberPicker`: a release faster than
 * [NumberPickerDefaults.MinFlingVelocity] throws the wheel with the velocity scaled by 1.6 and
 * decelerates on the `SLOW_FLING_INTERPOLATOR` curve for 1.5x the spline duration, every stop is
 * followed by a 300ms snap onto the nearest row, a tap on a row outside the selection band steps one
 * row over 300ms, and holding outside the band keeps stepping every [longPressUpdateInterval].
 *
 * @param value The current selected value. If outside [range], it will be coerced into the range.
 *   Pass [NumberPickerDefaults.IgnoredValue] together with [ignorable] to show the ignore bar.
 * @param onValueChange The callback invoked when the selected value changes.
 * @param modifier The modifier to be applied to the [NumberPicker].
 * @param enabled Whether the [NumberPicker] is enabled for user interaction.
 * @param range The range of selectable values.
 * @param label A function that converts a value to its display string.
 * @param visibleItemCount The number of visible items. Must be odd and at least 3.
 * @param wrapAround Whether the picker wraps around from the last item to the first. Ignored when
 *   the range is too short to fill the wheel.
 * @param colors The [NumberPickerColors] for this [NumberPicker].
 * @param textStyle The [TextStyle] for the picker items. Its font size is replaced by
 *   [focusTextSize] and [normalTextSize], which are dimensions rather than scalable sp values.
 * @param itemHeight The height of each item in the picker.
 * @param ignorable Whether the wheel carries one extra slot past [range] that renders the ignore
 *   bar instead of a value (`COUINumberPicker.setIgnorable`).
 * @param maxWidth The widest the picker may grow (`couiPickersMaxWidth`).
 * @param focusTextSize The text size of the centered row (`coui_numberpicker_textSize_big`).
 * @param normalTextSize The text size of the other rows (`coui_numberpicker_textSize_small`).
 * @param vibrateLevel The strength of the step tick (`couiVibrateLevel`).
 * @param longPressUpdateInterval How often a held row keeps stepping (`setOnLongPressUpdateInterval`).
 * @param onScrollingStop Invoked once a scroll settles, matching `OnScrollingStopListener`.
 */
@Composable
fun NumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    range: IntRange = 0..10,
    label: (Int) -> String = { it.toString() },
    visibleItemCount: Int = 3,
    wrapAround: Boolean = true,
    colors: NumberPickerColors = NumberPickerDefaults.colors(),
    textStyle: TextStyle = COUITheme.textStyles.title3,
    itemHeight: Dp = NumberPickerDefaults.ItemHeight,
    ignorable: Boolean = false,
    maxWidth: Dp = NumberPickerDefaults.MaxWidth,
    focusTextSize: Dp = NumberPickerDefaults.FocusTextSize,
    normalTextSize: Dp = NumberPickerDefaults.NormalTextSize,
    vibrateLevel: CouiVibrateLevel = CouiVibrateLevel.Crisp,
    longPressUpdateInterval: Duration = NumberPickerDefaults.LongPressUpdateInterval,
    onScrollingStop: (() -> Unit)? = null,
) {
    require(visibleItemCount % 2 == 1 && visibleItemCount >= 3) {
        "visibleItemCount must be odd and at least 3, but was $visibleItemCount"
    }
    require(range.first <= range.last) {
        "range must not be empty"
    }

    val effectiveRange = if (ignorable) range.first..(range.last + 1) else range
    val ignored = ignorable && value == NumberPickerDefaults.IgnoredValue
    val effectiveValue = if (ignored) range.last + 1 else value.coerceIn(range)
    val displayValue = if (ignored) "" else label(effectiveValue)

    val pickerHaptic = rememberCouiPickerHaptic()
    val pickerClick = rememberCouiPickerClick()
    val wheelColors = CouiWheelColors(
        normal = colors.unselectedTextColor(enabled),
        focus = colors.selectedTextColor(enabled),
    )

    Box(
        modifier = modifier.widthIn(max = maxWidth),
        contentAlignment = Alignment.Center,
    ) {
        WheelPicker(
            modifier = Modifier.fillMaxWidth(),
            value = effectiveValue,
            onValueChange = { selected ->
                val actual = if (ignorable && selected == range.last + 1) {
                    NumberPickerDefaults.IgnoredValue
                } else {
                    selected
                }
                onValueChange(actual)
            },
            valueRange = effectiveRange,
            label = "$displayValue, ${range.first} - ${range.last}",
            enabled = enabled,
            wrap = wrapAround,
            visibleItemCount = visibleItemCount,
            itemHeight = itemHeight,
            textSize = normalTextSize,
            focusTextSize = focusTextSize,
            textStyle = textStyle,
            repeatIntervalMillis = longPressUpdateInterval.inWholeMilliseconds.coerceAtLeast(1L),
            ignoreValue = if (ignorable) range.last + 1 else null,
            formatter = { selected ->
                if (ignorable && selected == range.last + 1) "" else label(selected)
            },
            colors = wheelColors,
            onStepFeedback = { velocity ->
                pickerHaptic(velocity, vibrateLevel)
                pickerClick()
            },
            onScrollingStop = onScrollingStop,
        )
    }
}

/** Binary-compatibility bridge for the [NumberPicker] overload that predates the picker attributes. */
@Suppress("DEPRECATION")
@Deprecated(
    message = "Migrated to the overload that adds the ignorable bar, unit sizing and feedback.",
    level = DeprecationLevel.HIDDEN,
)
@Composable
fun NumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    range: IntRange = 0..10,
    label: (Int) -> String = { it.toString() },
    visibleItemCount: Int = 3,
    wrapAround: Boolean = false,
    colors: NumberPickerColors = NumberPickerDefaults.colors(),
    textStyle: TextStyle = COUITheme.textStyles.title3,
    itemHeight: Dp = NumberPickerDefaults.ItemHeight,
) {
    NumberPicker(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        range = range,
        label = label,
        visibleItemCount = visibleItemCount,
        wrapAround = wrapAround,
        colors = colors,
        textStyle = textStyle,
        itemHeight = itemHeight,
    )
}

/** `COUINumberPicker.DECELERATION_RATE` = `log(0.78) / log(0.9)`. */
private const val DECELERATION_RATE = 2.3582018f

/** `ViewConfiguration.getScrollFriction()`. */
private const val FLING_FRICTION = 0.015f

/** `COUINumberPicker.computeDeceleration(0.84f)`: ppi * 386.0878 * friction. */
private fun physicalCoeff(density: Float): Float = density * 160f * 386.0878f * 0.84f

internal fun splineDeceleration(velocity: Float, density: Float = 1f): Float = ln(abs(velocity) * 0.35f / (FLING_FRICTION * physicalCoeff(density)))

internal fun splineFlingDistance(velocity: Float, density: Float = 1f): Float {
    val coeff = FLING_FRICTION * physicalCoeff(density)
    return coeff * exp((DECELERATION_RATE / (DECELERATION_RATE - 1f)) * splineDeceleration(velocity, density))
}

internal fun splineFlingDuration(velocity: Float, density: Float = 1f): Float = exp(splineDeceleration(velocity, density) / (DECELERATION_RATE - 1f)) * 1000f

/**
 * The two hairline rules a COUI picker container draws across the selected row, one at
 * `coui_selected_background_radius` above the center and one below, inset by
 * `coui_selected_background_horizontal_padding` (with no center background shadow).
 */
@Composable
fun PickerSelectionDividers(
    modifier: Modifier = Modifier,
    color: Color = COUITheme.colorScheme.dividerLine,
    horizontalInset: Dp = NumberPickerDefaults.SelectionDividerInset,
) {
    Box(
        modifier = modifier.couiPickerSelectionLines(
            color = color,
            horizontalInset = horizontalInset,
            selectionRadius = NumberPickerDefaults.SelectionDividerRadius,
        ),
    )
}

/**
 * Contains default values used by [NumberPicker].
 */
object NumberPickerDefaults {

    val ItemHeight = 45.dp

    /** The widest a picker may grow (`coui_number_picker_view_max_width`). */
    val MaxWidth = 640.dp

    /** The text size of the centered row (`coui_numberpicker_textSize_big`, 20dp). */
    val FocusTextSize = 20.dp

    /** The text size of the other rows (`coui_numberpicker_textSize_small`, 16dp). */
    val NormalTextSize = 16.dp

    /** Width of one ignore bar (`coui_numberpicker_ignore_bar_width`, 17.67dp). */
    val IgnoreBarWidth = 17.67.dp

    /** Height of one ignore bar (`coui_numberpicker_ignore_bar_height`, 1.67dp). */
    val IgnoreBarHeight = 1.67.dp

    /** Gap between the two ignore bars (`coui_numberpicker_ignore_bar_spacing`, 4.67dp). */
    val IgnoreBarSpacing = 4.67.dp

    /** Distance from the container center to a selection divider (`coui_selected_background_radius`). */
    val SelectionDividerRadius = 24.dp

    /** Horizontal inset of the selection dividers (`coui_selected_background_horizontal_padding`). */
    val SelectionDividerInset = 16.dp

    /** How often a held row keeps stepping (`DEFAULT_LONG_PRESS_UPDATE_INTERVAL`, 300ms). */
    val LongPressUpdateInterval = 300.milliseconds

    /** Below this release velocity the wheel snaps instead of flinging (`MINIMUM_FLING_VELOCITY`). */
    val MinFlingVelocity = 750f

    /** Upper bound of the release velocity (`MAX_VELOCITY`). */
    val MaxFlingVelocity = 5000f

    /** The value a wheel reports when its ignore bar is selected (`SELECTOR_INDEX_IGNORE`). */
    val IgnoredValue = Int.MIN_VALUE

    /**
     * Creates the default [NumberPickerColors] for a [NumberPicker].
     *
     * @param selectedTextColor The color for the selected (center) item text.
     * @param unselectedTextColor The color for unselected item text.
     * @param disabledSelectedTextColor The color for the selected item text when disabled.
     * @param disabledUnselectedTextColor The color for unselected item text when disabled.
     */
    @Composable
    fun colors(
        selectedTextColor: Color = COUITheme.colorScheme.onSurface,
        unselectedTextColor: Color = COUITheme.colorScheme.onSurfaceVariantActions,
        disabledSelectedTextColor: Color = COUITheme.colorScheme.disabledOnSecondary,
        disabledUnselectedTextColor: Color = COUITheme.colorScheme.disabledOnSecondary,
    ): NumberPickerColors = remember(
        selectedTextColor,
        unselectedTextColor,
        disabledSelectedTextColor,
        disabledUnselectedTextColor,
    ) {
        NumberPickerColors(
            selectedTextColor = selectedTextColor,
            unselectedTextColor = unselectedTextColor,
            disabledSelectedTextColor = disabledSelectedTextColor,
            disabledUnselectedTextColor = disabledUnselectedTextColor,
        )
    }
}

/**
 * The colors for a [NumberPicker].
 *
 * @see NumberPickerDefaults.colors
 */
@Immutable
data class NumberPickerColors(
    private val selectedTextColor: Color,
    private val unselectedTextColor: Color,
    private val disabledSelectedTextColor: Color,
    private val disabledUnselectedTextColor: Color,
) {

    @Stable
    internal fun selectedTextColor(enabled: Boolean): Color = if (enabled) selectedTextColor else disabledSelectedTextColor

    @Stable
    internal fun unselectedTextColor(enabled: Boolean): Color = if (enabled) unselectedTextColor else disabledUnselectedTextColor
}
