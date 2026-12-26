// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.picker

// Ported from COUI-Kit (ItosEO/COUI-Kit@8a09da4) coui/src/main/java/com/itos/coui/picker/CouiWheelMotion.kt.

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import io.github.suqi8.coui.kmp.basic.NumberPickerDefaults
import io.github.suqi8.coui.kmp.basic.splineFlingDistance
import io.github.suqi8.coui.kmp.basic.splineFlingDuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** Clock 17 COUINumberPicker 的主惯性曲线与对齐曲线（跨平台通用实现）；不替换原厂运动曲线。 */
internal class CouiWheelMotion(
    private val density: Float,
    private val scope: CoroutineScope,
    initial: Int,
    val range: IntRange,
    wrap: Boolean,
    visibleItemCount: Int,
    step: Float,
    private val diffusion: Float,
) {
    var step: Float = step
        private set
    private val count = range.last.toLong() - range.first.toLong() + 1L
    val wrap = wrap && count > visibleItemCount.toLong()
    var value by mutableIntStateOf(initial)
        private set
    var offset by mutableFloatStateOf(0f)
        private set
    var velocity by mutableFloatStateOf(0f)
        private set
    var onChange: (Int) -> Unit = {}
    var onStepFeedback: (Float) -> Unit = {}
    private var job: Job? = null
    private var mainRunning = false
    private var touching = false
    private var controlled = initial
    private var disposed = false
    var busy by mutableStateOf(false)
        private set
    private var lastDelta = 0
    private var dragRemainder = 0f
    private val pitch get() = step + diffusion

    /** 一次只渲染少量邻项；范围大小必须为常量时间计算，不能在 draw 中遍历 IntRange。 */
    fun display(relative: Int): Int? {
        val next = value.toLong() + relative
        return if (wrap) {
            (range.first.toLong() + floorMod(next - range.first.toLong(), count)).toInt()
        } else {
            next.takeIf { it >= range.first.toLong() && it <= range.last.toLong() }?.toInt()
        }
    }

    fun sync(next: Int) {
        if (next == controlled) return
        controlled = next
        if (next != value) reset(next)
    }

    /** 吸附完成后才处理宿主拒绝的候选；拖动期间不能回写旧值。 */
    fun reconcile(next: Int) {
        if (!disposed && !busy && !touching && value != next) {
            value = next
            offset = 0f
        }
    }

    private fun stopAnimation() {
        job?.cancel()
        job = null
        mainRunning = false
    }

    fun stop() {
        touching = false
        stopAnimation()
        busy = false
    }

    fun reset(next: Int) {
        stop()
        value = next
        offset = 0f
    }

    fun dispose() {
        disposed = true
        stop()
    }

    /** 测量阶段同步切换步长；旧像素位移不能继续驱动新几何，不产生业务回调。 */
    fun resize(step: Float) {
        reset(controlled)
        this.step = step
    }

    /** DOWN 中断旧曲线，但保留当前像素位置供下一个事件按原厂规则对齐。 */
    fun begin() {
        if (disposed) return
        stopAnimation()
        touching = true
        busy = true
        dragRemainder = 0f
        lastDelta = 0
        velocity = 0f
    }

    fun beginDrag() {
        if (disposed) return
        stopAnimation()
        touching = true
        busy = true
    }

    fun drag(delta: Float) {
        if (disposed) return
        val total = dragRemainder + delta
        lastDelta = total.toInt()
        dragRemainder = total - lastDelta
        scroll(lastDelta)
    }

    private fun scroll(delta: Int) {
        if (!wrap && (
                (value == range.first && delta > 0 && offset + delta >= 0) ||
                    (value == range.last && delta < 0 && offset + delta <= 0)
                )
        ) {
            offset = 0f
            return
        }
        offset += delta
        while (offset > step * .95f + diffusion) {
            val next = display(-1) ?: run {
                offset = 0f
                return
            }
            offset = (offset - pitch).toInt().toFloat()
            change(next)
        }
        while (offset < -step * .95f - diffusion) {
            val next = display(1) ?: run {
                offset = 0f
                return
            }
            offset = (offset + pitch).toInt().toFloat()
            change(next)
        }
    }

    private fun change(next: Int) {
        if (value != next) {
            value = next
            onStepFeedback(velocity)
            onChange(next)
        }
    }

    /** 同步结算中途停止的一步，然后再对新的方向做范围判断。 */
    private fun alignInterruptedStep() {
        val direction = if (abs(offset) > pitch / 2f) {
            if (offset > 0f) -1 else 1
        } else {
            0
        }
        if (direction != 0) display(direction)?.let(::change)
        offset = 0f
    }

    fun canStep(direction: Int) = display(direction) != null

    fun keyboardStep(direction: Int): Boolean {
        if (disposed || touching || !canStep(direction)) return false
        if (!mainRunning) tap(direction)
        return true
    }

    fun tap(direction: Int) {
        if (disposed) return
        stopAnimation()
        alignInterruptedStep()
        if (display(direction) == null) {
            busy = touching
            return
        }
        velocity = 0f
        animate(
            easing = SlowFlingEasing,
            isFling = true,
            distance = (-direction * pitch).toInt(),
            durationMillis = STEP_DURATION_MILLIS,
        )
    }

    /** 普通 UP 保留已启动的单步；CANCEL 终止旧任务后仅吸附已存在的位移。 */
    fun releaseTap(cancelled: Boolean = false) {
        if (disposed) return
        touching = false
        if (cancelled) {
            stopAnimation()
            settle()
        } else if (job == null) {
            settle()
        }
    }

    fun end(releaseVelocity: Float, cancelled: Boolean) {
        if (disposed) return
        touching = false
        if (cancelled) {
            stopAnimation()
            settle()
            return
        }
        velocity = abs(releaseVelocity)
        if (abs(releaseVelocity) > NumberPickerDefaults.MinFlingVelocity) {
            val clamped = releaseVelocity.coerceIn(-NumberPickerDefaults.MaxFlingVelocity, NumberPickerDefaults.MaxFlingVelocity)
            val speed = clamped * DAMP_RATIO
            val absSpeed = abs(speed)
            val distance = splineFlingDistance(absSpeed, density).toDouble()
            val rounded = if (distance > pitch) distance - distance % pitch else distance % pitch
            val travel = if (speed < 0f) {
                -(rounded + lastDelta + (offset - lastDelta) % pitch)
            } else {
                rounded + lastDelta - (offset + lastDelta) % pitch
            }
            val duration = (splineFlingDuration(absSpeed, density) * FLING_DURATION_MULTIPLIER).roundToInt()
            animate(
                easing = SlowFlingEasing,
                isFling = true,
                distance = travel.toInt(),
                durationMillis = duration,
            )
        } else {
            settle()
        }
    }

    fun settle() {
        if (disposed) return
        var target = -offset.toInt()
        if (abs(target) > pitch / 2f) target += (if (target > 0) -pitch else pitch).toInt()
        if (target == 0) {
            stopAnimation()
            offset = 0f
            busy = touching
            return
        }
        animate(
            easing = AdjustEasing,
            isFling = false,
            distance = target,
            durationMillis = SNAP_DURATION_MILLIS,
        )
    }

    private fun animate(
        easing: Easing,
        isFling: Boolean,
        distance: Int,
        durationMillis: Int,
    ) {
        if (disposed) return
        stopAnimation()
        mainRunning = isFling
        busy = true
        val safeDuration = durationMillis.coerceAtLeast(1)
        job = scope.launch {
            var previous = 0
            val startNanos = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val fraction = ((now - startNanos) / 1_000_000f / safeDuration).coerceIn(0f, 1f)
                val current = (distance * easing.transform(fraction)).roundToInt()
                scroll(current - previous)
                previous = current
                if (fraction >= 1f) break
            }
            job = null
            mainRunning = false
            if (isFling) {
                settle()
            } else {
                offset = 0f
                busy = touching
            }
        }
    }
}

private fun floorMod(x: Long, y: Long): Long {
    val r = x % y
    return if (r < 0L) r + y else r
}

private const val STEP_DURATION_MILLIS = 300
private const val SNAP_DURATION_MILLIS = 300
private const val DAMP_RATIO = 1.6f
private const val FLING_DURATION_MULTIPLIER = 1.5f
private val SlowFlingEasing: Easing = CubicBezierEasing(0f, 0.23f, 0.1f, 1f)
private val AdjustEasing: Easing = CubicBezierEasing(0f, 0f, 0.4f, 1f)
