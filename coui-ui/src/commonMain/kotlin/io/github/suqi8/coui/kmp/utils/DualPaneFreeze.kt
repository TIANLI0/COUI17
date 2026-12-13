// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Coordinates static snapshot freezing between the primary (left) and secondary (right) panes of a
 * wide-screen split layout so scrolling one pane freezes the idle opposite pane into a static GPU
 * snapshot without re-running its blur passes every frame.
 *
 * - Keeps a brief grace window ([releaseGraceMillis]) after scrolling stops to avoid re-capturing
 *   on consecutive flicks.
 * - Tracks per-pane touch state independently so touching a frozen pane unfreezes it on the exact
 *   touch-down frame, while simultaneous two-hand scrolling keeps both panes live with zero
 *   freeze/unfreeze thrashing.
 */
@Stable
class DualPaneFreezeController(
    private val releaseGraceMillis: Long = DEFAULT_RELEASE_GRACE_MILLIS,
) {
    private var primaryScrollCount by mutableIntStateOf(0)
    private var secondaryScrollCount by mutableIntStateOf(0)
    private var primaryPulseActive by mutableStateOf(false)
    private var secondaryPulseActive by mutableStateOf(false)
    private var primaryTouching by mutableStateOf(false)
    private var secondaryTouching by mutableStateOf(false)
    private var primaryReleaseJob: Job? = null
    private var secondaryReleaseJob: Job? = null

    /** True while the primary pane is actively scrolling or inside its post-scroll grace window. */
    val isPrimaryScrolling: Boolean
        get() = primaryScrollCount > 0 || primaryPulseActive

    /** True while the secondary pane is actively scrolling or inside its post-scroll grace window. */
    val isSecondaryScrolling: Boolean
        get() = secondaryScrollCount > 0 || secondaryPulseActive

    /** True while at least one pointer is currently pressed inside the primary pane. */
    val isPrimaryTouching: Boolean
        get() = primaryTouching

    /** True while at least one pointer is currently pressed inside the secondary pane. */
    val isSecondaryTouching: Boolean
        get() = secondaryTouching

    /** Records scroll movement from a nested scroll container in the given pane. */
    fun pulseScroll(isSecondaryPane: Boolean, scope: CoroutineScope) {
        if (isSecondaryPane) {
            secondaryPulseActive = true
            secondaryReleaseJob?.cancel()
            secondaryReleaseJob = scope.launch {
                delay(releaseGraceMillis)
                secondaryPulseActive = false
            }
        } else {
            primaryPulseActive = true
            primaryReleaseJob?.cancel()
            primaryReleaseJob = scope.launch {
                delay(releaseGraceMillis)
                primaryPulseActive = false
            }
        }
    }

    /** Updates whether a pointer is currently pressed in the given pane. */
    fun setPaneTouching(isSecondaryPane: Boolean, touching: Boolean) {
        if (isSecondaryPane) {
            if (secondaryTouching == touching) return
            secondaryTouching = touching
            if (touching) {
                primaryReleaseJob?.cancel()
                primaryPulseActive = false
            }
        } else {
            if (primaryTouching == touching) return
            primaryTouching = touching
            if (touching) {
                secondaryReleaseJob?.cancel()
                secondaryPulseActive = false
            }
        }
    }

    /** Marks a scrollable list/grid/pager in the given pane as actively scrolling. */
    fun beginScrolling(isSecondaryPane: Boolean) {
        if (isSecondaryPane) {
            secondaryScrollCount++
        } else {
            primaryScrollCount++
        }
    }

    /** Releases a prior [beginScrolling] mark and starts the post-scroll grace window if idle. */
    fun endScrolling(isSecondaryPane: Boolean, scope: CoroutineScope?) {
        if (isSecondaryPane) {
            secondaryScrollCount = (secondaryScrollCount - 1).coerceAtLeast(0)
            if (secondaryScrollCount == 0 && scope != null && !primaryTouching) {
                pulseScroll(isSecondaryPane = true, scope = scope)
            }
        } else {
            primaryScrollCount = (primaryScrollCount - 1).coerceAtLeast(0)
            if (primaryScrollCount == 0 && scope != null && !secondaryTouching) {
                pulseScroll(isSecondaryPane = false, scope = scope)
            }
        }
    }

    /**
     * Returns whether the pane described by [isSecondaryPane] should currently be frozen into a
     * [StaticSnapshotHost].
     */
    fun shouldFreezePane(
        isSecondaryPane: Boolean,
        isTopEntry: Boolean = true,
        animating: Boolean = false,
        exiting: Boolean = false,
        previewing: Boolean = false,
        secondaryPaneAnimating: Boolean = false,
    ): Boolean {
        if (animating || exiting || previewing) return false
        return if (isSecondaryPane) {
            isTopEntry && isPrimaryScrolling && !isSecondaryScrolling && !secondaryTouching
        } else {
            (isSecondaryScrolling || secondaryPaneAnimating) && !isPrimaryScrolling && !primaryTouching
        }
    }

    companion object {
        const val DEFAULT_RELEASE_GRACE_MILLIS: Long = 320L
    }
}

/** Remembers a [DualPaneFreezeController] for coordinating primary/secondary pane freezing. */
@Composable
fun rememberDualPaneFreezeController(
    releaseGraceMillis: Long = DualPaneFreezeController.DEFAULT_RELEASE_GRACE_MILLIS,
): DualPaneFreezeController = remember(releaseGraceMillis) {
    DualPaneFreezeController(releaseGraceMillis = releaseGraceMillis)
}

/** Reports an individual scrollable state's active scrolling status to [controller]. */
@Composable
fun ReportDualPaneScrolling(
    controller: DualPaneFreezeController,
    isSecondaryPane: Boolean,
    active: Boolean,
) {
    val scope = rememberCoroutineScope()
    DisposableEffect(controller, isSecondaryPane, active) {
        if (!active) {
            onDispose {}
        } else {
            controller.beginScrolling(isSecondaryPane)
            onDispose {
                controller.endScrolling(isSecondaryPane, scope)
            }
        }
    }
}

/**
 * Observes nested scroll deltas and initial pointer presses on a dual-pane container so all
 * scrollable child routes automatically coordinate with [controller].
 */
@Composable
fun Modifier.dualPaneScrollAndTouchObserver(
    controller: DualPaneFreezeController,
    isSecondaryPane: Boolean,
): Modifier {
    val scope = rememberCoroutineScope()
    val connection = remember(controller, isSecondaryPane, scope) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (abs(available.x) > 0.5f || abs(available.y) > 0.5f) {
                    controller.pulseScroll(isSecondaryPane, scope)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (abs(consumed.x) > 0.5f || abs(consumed.y) > 0.5f) {
                    controller.pulseScroll(isSecondaryPane, scope)
                }
                return Offset.Zero
            }
        }
    }
    return this
        .pointerInput(controller, isSecondaryPane) {
            try {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        controller.setPaneTouching(
                            isSecondaryPane = isSecondaryPane,
                            touching = event.changes.any { it.pressed },
                        )
                    }
                }
            } finally {
                controller.setPaneTouching(isSecondaryPane = isSecondaryPane, touching = false)
            }
        }
        .nestedScroll(connection)
}
