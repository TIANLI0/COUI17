// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.line

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath

// ============================================================================
// Unified 1.80dp top-bar linear icon set (visual bounds 4.4..19.6 in 24dp box).
// ============================================================================

/** 顶栏返回箭头（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarBack: ImageVector
    get() = _topBarBack

private val _topBarBack: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarBack",
        paths = listOf("M14.5,5.6L8.2,12L14.5,18.4"),
    )
}

/** 顶栏首页（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarHome: ImageVector
    get() = _topBarHome

private val _topBarHome: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarHome",
        paths = listOf(
            "M4.6,11.3C4.6,10.15 5.05,9.55 5.95,8.8L10.65,4.9C11.45,4.24 12.55,4.24 13.35,4.9" +
                "L18.05,8.8C18.95,9.55 19.4,10.15 19.4,11.3V16.65C19.4,18.55 18.55,19.4 16.65,19.4" +
                "H15.25C14.75,19.4 14.5,19.15 14.5,18.65V15.9C14.5,14.52 13.38,13.4 12,13.4" +
                "C10.62,13.4 9.5,14.52 9.5,15.9V18.65C9.5,19.15 9.25,19.4 8.75,19.4H7.35" +
                "C5.45,19.4 4.6,18.55 4.6,16.65V11.3Z",
        ),
    )
}

/** 顶栏稍后再看时钟（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarWatchLater: ImageVector
    get() = _topBarWatchLater

private val _topBarWatchLater: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarWatchLater",
        paths = listOf(
            circlePath(12f, 12f, 7.6f),
            "M12,8.1V12L14.6,13.5",
        ),
    )
}

/** 顶栏投屏（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarCast: ImageVector
    get() = _topBarCast

private val _topBarCast: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarCast",
        paths = listOf(
            "M4.6,10.5V8.4C4.6,6.4 5.6,5.4 7.6,5.4H16.4C18.4,5.4 19.4,6.4 19.4,8.4V15.6" +
                "C19.4,17.6 18.4,18.6 16.4,18.6H14.5",
            "M4.8,14.0A4.5,4.5 0 0,1 9.3,18.5",
            "M4.8,17.0A1.5,1.5 0 0,1 6.3,18.5",
        ),
    )
}

/** 顶栏分享（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarShare: ImageVector
    get() = _topBarShare

private val _topBarShare: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarShare",
        paths = listOf(
            "M12,13.6V4.6",
            "M8.8,7.7L12,4.4L15.2,7.7",
            "M7.8,9.8H7.2C5.4,9.8 4.6,10.6 4.6,12.4V16.6C4.6,18.4 5.4,19.2 7.2,19.2" +
                "H16.8C18.6,19.2 19.4,18.4 19.4,16.6V12.4C19.4,10.6 18.6,9.8 16.8,9.8H16.2",
        ),
    )
}

/** 顶栏听视频 / 纯音频耳机（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarAudioOnly: ImageVector
    get() = _topBarAudioOnly

private val _topBarAudioOnly: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarAudioOnly",
        paths = listOf(
            "M5.2,14.2V11.8C5.2,8.0 8.2,5.0 12,5.0C15.8,5.0 18.8,8.0 18.8,11.8V14.2",
            roundedRectPath(4.6f, 13.0f, 3.0f, 5.4f, 1.4f),
            roundedRectPath(16.4f, 13.0f, 3.0f, 5.4f, 1.4f),
        ),
    )
}

/** 顶栏画中画（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarPip: ImageVector
    get() = _topBarPip

private val _topBarPip: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarPip",
        paths = listOf(
            roundedRectPath(4.4f, 5.6f, 15.2f, 12.8f, 3.0f),
            roundedRectPath(11.6f, 11.4f, 5.4f, 4.4f, 1.2f),
        ),
    )
}

/** 顶栏视频统计信息（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarStats: ImageVector
    get() = _topBarStats

private val _topBarStats: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarStats",
        paths = listOf(
            circlePath(12f, 12f, 7.6f),
            "M12,11.2V15.4",
            circlePath(12f, 8.6f, 0.45f),
        ),
    )
}

/** 顶栏空降跳过片段（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarSponsor: ImageVector
    get() = _topBarSponsor

private val _topBarSponsor: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarSponsor",
        paths = listOf(
            "M6.6,7.0L13.6,12L6.6,17.0Z",
            "M16.8,7.2V16.8",
        ),
    )
}

/** 顶栏定时关闭秒表（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarSleepTimer: ImageVector
    get() = _topBarSleepTimer

private val _topBarSleepTimer: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarSleepTimer",
        paths = listOf(
            "M9.7,4.4H14.3",
            circlePath(12f, 13.4f, 6.2f),
            "M12,13.4L14.5,10.9",
        ),
    )
}

/** 顶栏自动连播开启（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarAutoPlay: ImageVector
    get() = _topBarAutoPlay

private val _topBarAutoPlay: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarAutoPlay",
        paths = listOf(
            "M19.48,10.68A7.6,7.6 0 1,1 17.37,6.63",
            "M17.8,4.5L17.37,6.63L15.2,7.05",
            "M10.1,8.9L15.5,12L10.1,15.1Z",
        ),
    )
}

/** 顶栏自动连播关闭（1.80dp 统一视觉框 + 斜杠）。 */
val COUIIcons.Line.TopBarAutoPlayOff: ImageVector
    get() = _topBarAutoPlayOff

private val _topBarAutoPlayOff: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarAutoPlayOff",
        paths = listOf(
            "M19.48,10.68A7.6,7.6 0 0,1 18.89,15.21",
            "M15.21,18.89A7.6,7.6 0 0,1 5.11,8.79",
            "M8.79,5.11A7.6,7.6 0 0,1 17.37,6.63",
            "M17.8,4.5L17.37,6.63L15.2,7.05",
            "M13.4,10.8L15.5,12L15.0,12.3",
            "M10.1,12.8V15.1L11.6,14.2",
            "M4.8,4.8L19.2,19.2",
        ),
    )
}

/** 顶栏更多三点（1.80dp 统一视觉框）。 */
val COUIIcons.Line.TopBarMore: ImageVector
    get() = _topBarMore

private val _topBarMore: ImageVector by lazy {
    outlineVector(
        name = "Line.TopBarMore",
        paths = listOf(
            circlePath(6.6f, 12f, 0.7f),
            circlePath(12f, 12f, 0.7f),
            circlePath(17.4f, 12f, 0.7f),
        ),
    )
}
