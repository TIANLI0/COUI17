// Copyright 2025, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.window

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.suqi8.coui.kmp.blur.isBlurEnabled
import io.github.suqi8.coui.kmp.layout.BottomSheetContentLayout
import io.github.suqi8.coui.kmp.layout.BottomSheetDefaults
import io.github.suqi8.coui.kmp.shader.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.theme.LocalDismissState
import io.github.suqi8.coui.kmp.utils.DialogReleaseInput
import io.github.suqi8.coui.kmp.utils.ProvideHostWindowBackdrop
import io.github.suqi8.coui.kmp.utils.RemovePlatformDialogDefaultEffects
import io.github.suqi8.coui.kmp.utils.WindowNavigationEventScope
import io.github.suqi8.coui.kmp.utils.platformDialogProperties
import io.github.suqi8.coui.kmp.utils.rememberHostWindowBackdrop

/**
 * A bottom sheet that slides up from the bottom of the screen, rendered at window level without `Scaffold`.
 *
 * Use [LocalDismissState] inside `content` to request dismissal from inner composables.
 *
 * @param show Whether the [WindowBottomSheet] is shown.
 * @param modifier The modifier to be applied to the [WindowBottomSheet].
 * @param title Optional title centered in the top toolbar of the [WindowBottomSheet].
 * @param subtitle Optional subtitle centered below [title] in the top toolbar.
 * @param startAction Optional [Composable] to display on the start side of the toolbar (e.g. a close button).
 * @param endAction Optional [Composable] to display on the end side of the toolbar (e.g. a submit button).
 * @param backgroundColor The background color of the [WindowBottomSheet].
 * @param enableWindowDim Whether to dim the window behind the [WindowBottomSheet].
 * @param cornerRadius The corner radius of the top corners of the [WindowBottomSheet].
 * @param sheetMaxWidth The maximum width of the [WindowBottomSheet].
 * @param onDismissRequest Will called when the user tries to dismiss the Dialog by clicking outside or pressing the back button.
 * @param onDismissFinished The callback when the [WindowBottomSheet] is completely dismissed.
 * @param outsideMargin The margin outside the [WindowBottomSheet].
 * @param insideMargin The margin inside the [WindowBottomSheet].
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding.
 * @param dragHandleColor The color of the drag handle at the top.
 * @param showDragHandle Whether to draw the drag handle bar at the top of the sheet. ColorOS 17
 *   panels hide it by default (`false`), keeping a slim transparent strip so the panel stays
 *   draggable while toolbar actions sit 15–16dp below the top edge.
 * @param showInMaxHeight Whether the panel takes the maximum height instead of wrapping its content.
 * @param allowDismiss Whether to allow dismissing the sheet via drag or back gesture.
 * @param dismissOnClickOutside Whether tapping outside the panel dismisses it while [allowDismiss] is true.
 * @param draggable Whether the panel follows drag gestures.
 * @param enablePullUp Whether the panel can be pulled above its resting position with resistance.
 * @param enableNestedScroll Whether to enable nested scrolling for the content.
 * @param topScrollBlur Whether scrollable content renders a progressive blur and transparent fading
 *   edge along the top of the content viewport once scrolled.
 * @param content The [Composable] content of the [WindowBottomSheet].
 */
@Composable
fun WindowBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    backgroundColor: Color = BottomSheetDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = BottomSheetDefaults.insideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    showDragHandle: Boolean = false,
    showInMaxHeight: Boolean = false,
    allowDismiss: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    draggable: Boolean = true,
    enablePullUp: Boolean = true,
    enableNestedScroll: Boolean = true,
    topScrollBlur: Boolean = true,
    panelPaddingBottom: Dp = BottomSheetDefaults.PanelPaddingBottom,
    headerBottomPadding: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val statusBarsPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val captionBarPadding = WindowInsets.captionBar.asPaddingValues().calculateTopPadding()
    val displayCutoutPadding = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val safeTopInset = remember(statusBarsPadding, captionBarPadding, displayCutoutPadding) {
        maxOf(statusBarsPadding, captionBarPadding, displayCutoutPadding)
    }

    val currentOnDismissRequest = rememberUpdatedState(onDismissRequest)
    var hostMounted by remember { mutableStateOf(false) }
    val hostBackdrop = rememberHostWindowBackdrop(show || hostMounted)
    val blurActive = isBlurEnabled() && isRuntimeShaderSupported()

    BottomSheetContentLayout(
        show = show,
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        dragHandleColor = dragHandleColor,
        showDragHandle = showDragHandle,
        popupHost = { visible, hostContent ->
            if (visible) {
                DisposableEffect(Unit) {
                    hostMounted = true
                    onDispose { hostMounted = false }
                }
                Dialog(
                    onDismissRequest = {
                        if (allowDismiss) {
                            currentOnDismissRequest.value?.invoke()
                        }
                    },
                    properties = platformDialogProperties(),
                ) {
                    RemovePlatformDialogDefaultEffects()
                    DialogReleaseInput(release = !show)
                    WindowNavigationEventScope {
                        ProvideHostWindowBackdrop(hostBackdrop.value) {
                            hostContent()
                        }
                    }
                }
            }
        },
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        showInMaxHeight = showInMaxHeight,
        allowDismiss = allowDismiss,
        dismissOnClickOutside = dismissOnClickOutside,
        draggable = draggable,
        enablePullUp = enablePullUp,
        enableNestedScroll = enableNestedScroll,
        topScrollBlur = topScrollBlur,
        topInset = safeTopInset,
        panelPaddingBottom = panelPaddingBottom,
        headerBottomPadding = headerBottomPadding,
        backdropReady = { !blurActive || hostBackdrop.value != null },
        windowed = true,
        content = {
            CompositionLocalProvider(
                LocalDismissState provides {
                    currentOnDismissRequest.value?.invoke()
                },
            ) {
                content()
            }
        },
    )
}
