// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.line

import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.NavFeedShape
import io.github.suqi8.coui.kmp.icon.internal.NavMessagesShape
import io.github.suqi8.coui.kmp.icon.internal.NavProfileShape
import io.github.suqi8.coui.kmp.icon.internal.UNIFIED_STROKE_WIDTH
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.outlineVector
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath

// ============================================================================
// Bottom navigation outlines
// ============================================================================

/** 底栏首页（圆润 1.80dp 线性轮廓）。 */
val COUIIcons.Line.NavHome: ImageVector
    get() = _navHome

private val _navHome: ImageVector by lazy {
    outlineVector(
        name = "Line.NavHome",
        paths = listOf(
            "M3.3,11.2C3.3,9.85 3.82,9.18 4.9,8.28L10.38,3.68C11.32,2.88 12.68,2.88 13.62,3.68" +
                "L19.1,8.28C20.18,9.18 20.7,9.85 20.7,11.2V17.4C20.7,19.65 19.6,20.75 17.35,20.75" +
                "H15.7C15.15,20.75 14.85,20.45 14.85,19.9V16.65C14.85,15.08 13.57,13.8 12,13.8" +
                "C10.43,13.8 9.15,15.08 9.15,16.65V19.9C9.15,20.45 8.85,20.75 8.3,20.75H6.65" +
                "C4.4,20.75 3.3,19.65 3.3,17.4Z",
        ),
    )
}

/** Bottom navigation Follow (1.80dp rounded dual-person outline, paired with [io.github.suqi8.coui.kmp.icon.solid.NavFollow]). */
val COUIIcons.Line.NavFollow: ImageVector
    get() = _navFollow

private val _navFollow: ImageVector by lazy {
    outlineVector(
        name = "Line.NavFollow",
        paths = listOf(
            circlePath(9.2f, 7.8f, 3.0f),
            "M3.3,18.9C3.3,15.65 5.8,13.8 9.2,13.8C12.6,13.8 15.1,15.65 15.1,18.9" +
                "C15.1,20.05 14.35,20.75 13.0,20.75H5.4C4.05,20.75 3.3,20.05 3.3,18.9Z",
            circlePath(16.6f, 8.9f, 2.25f),
            "M16.4,14.1C19.0,14.35 20.7,15.9 20.7,18.35C20.7,19.45 20.0,20.15 18.75,20.15H17.5",
        ),
    )
}

/** 底栏动态（1.80dp 线性气泡 + 双正文线）。 */
val COUIIcons.Line.NavDynamic: ImageVector
    get() = _navDynamic

private val _navDynamic: ImageVector by lazy {
    outlineVector(
        name = "Line.NavDynamic",
        paths = listOf(
            "M6.8,3.5H17.2C19.65,3.5 20.9,4.75 20.9,7.2V14.1C20.9,16.55 19.65,17.8 17.2,17.8" +
                "H10.2C9.2,17.8 8.65,17.95 7.85,18.52L5.05,20.52C4.05,21.22 3.1,20.72 3.1,19.5" +
                "V7.2C3.1,4.75 4.35,3.5 6.8,3.5Z",
            "M7.9,8.9H16.1",
            "M7.9,12.6H13.5",
        ),
    )
}

/** 底栏我的（1.80dp 线性圆头与柔肩）。 */
val COUIIcons.Line.NavMe: ImageVector
    get() = _navMe

private val _navMe: ImageVector by lazy {
    outlineVector(
        name = "Line.NavMe",
        paths = listOf(
            circlePath(12f, 7.5f, 3.4f),
            "M4.3,18.6C4.3,15.55 7.4,13.8 12,13.8C16.6,13.8 19.7,15.55 19.7,18.6" +
                "C19.7,19.95 18.85,20.75 17.2,20.75H6.8C5.15,20.75 4.3,19.95 4.3,18.6Z",
        ),
    )
}

/** 底栏信息流首页（1.90dp 线性房子轮廓，与 [io.github.suqi8.coui.kmp.icon.solid.Feed] 成对）。 */
val COUIIcons.Line.Feed: ImageVector
    get() = _feed

private val _feed: ImageVector by lazy { outlineVector("Line.Feed", shape = NavFeedShape) }

/** 底栏消息（1.90dp 线性气泡轮廓，与 [io.github.suqi8.coui.kmp.icon.solid.Messages] 成对）。 */
val COUIIcons.Line.Messages: ImageVector
    get() = _messages

private val _messages: ImageVector by lazy { outlineVector("Line.Messages", shape = NavMessagesShape) }

/** 底栏个人主页（1.90dp 线性人形轮廓，与 [io.github.suqi8.coui.kmp.icon.solid.Profile] 成对）。 */
val COUIIcons.Line.Profile: ImageVector
    get() = _profile

private val _profile: ImageVector by lazy { outlineVector("Line.Profile", shape = NavProfileShape) }

// ============================================================================
// Video action, comment, web & search outlines
// ============================================================================

/** 操作栏收藏星标（1.80dp 圆角五角星轮廓）。 */
val COUIIcons.Line.ActionStar: ImageVector
    get() = _actionStar

private val _actionStar: ImageVector by lazy {
    outlineVector(
        name = "Line.ActionStar",
        paths = listOf(
            "M11.15,3.68C11.5,2.95 12.5,2.95 12.85,3.68L14.85,7.82C14.99,8.11 15.27,8.31 15.59,8.36" +
                "L20.12,9.02C20.92,9.14 21.24,10.12 20.66,10.68L17.39,13.88" +
                "C17.16,14.1 17.05,14.43 17.11,14.75L17.88,19.28C18.02,20.08 17.18,20.69 16.46,20.31" +
                "L12.42,18.18C12.13,18.03 11.87,18.03 11.58,18.18L7.54,20.31" +
                "C6.82,20.69 5.98,20.08 6.12,19.28L6.89,14.75C6.95,14.43 6.84,14.1 6.61,13.88" +
                "L3.34,10.68C2.76,10.12 3.08,9.14 3.88,9.02L8.41,8.36" +
                "C8.73,8.31 9.01,8.11 9.15,7.82L11.15,3.68Z",
        ),
    )
}

/** 投币未激活态（1.80dp 线性圆币与 B 字）。 */
val COUIIcons.Line.Coin: ImageVector
    get() = _coin

private val _coin: ImageVector by lazy {
    outlineVector(
        name = "Line.Coin",
        paths = listOf(
            circlePath(12f, 12f, 8.8f),
            "M9.6,7.9V16.1H12.75C14.18,16.1 15.1,15.22 15.1,13.9C15.1,12.78 14.42,12.02 13.35,11.82" +
                "C14.15,11.58 14.68,10.92 14.68,10C14.68,8.75 13.82,7.9 12.45,7.9H9.6Z",
            "M9.6,11.8H12.7",
        ),
    )
}

/** 稍后再看（1.80dp 线性大表盘时钟）。 */
val COUIIcons.Line.WatchLater: ImageVector
    get() = _watchLater

private val _watchLater: ImageVector by lazy {
    outlineVector(
        name = "Line.WatchLater",
        paths = listOf(
            circlePath(12f, 12f, 8.8f),
            "M12,7.6V12L15,13.8",
        ),
    )
}

/** 下载未激活态（1.80dp 线性向下箭头与托盘）。 */
val COUIIcons.Line.Download: ImageVector
    get() = _download

private val _download: ImageVector by lazy {
    outlineVector(
        name = "Line.Download",
        paths = listOf(
            "M12,4.4V14.8",
            "M8.1,11.0L12,14.9L15.9,11.0",
            "M4.8,17.0V18.0C4.8,19.1 5.6,19.8 6.8,19.8H17.2C18.4,19.8 19.2,19.1 19.2,18.0V17.0",
        ),
    )
}

/** 分享未激活态（1.80dp 线性向上分享箭头与框）。 */
val COUIIcons.Line.Share: ImageVector
    get() = _share

private val _share: ImageVector by lazy {
    outlineVector(
        name = "Line.Share",
        paths = listOf(
            "M12,13.8V3.6",
            "M8.3,7.2L12,3.4L15.7,7.2",
            "M7.6,9.5H6.8C4.8,9.5 3.8,10.5 3.8,12.5V17.4C3.8,19.4 4.8,20.4 6.8,20.4" +
                "H17.2C19.2,20.4 20.2,19.4 20.2,17.4V12.5C20.2,10.5 19.2,9.5 17.2,9.5H16.4",
        ),
    )
}

/** 统计信息浮窗未开启态（1.80dp 圆角外框 + 右下角圆角空心悬浮小窗）。 */
val COUIIcons.Line.StatsFloatingWindow: ImageVector
    get() = _statsFloatingWindow

private val _statsFloatingWindow: ImageVector by lazy {
    outlineVector(
        name = "Line.StatsFloatingWindow",
        paths = listOf(
            roundedRectPath(3.6f, 4.8f, 16.8f, 14.4f, 3.2f),
            roundedRectPath(10.8f, 11.0f, 6.8f, 5.4f, 1.4f),
        ),
    )
}

/** 点赞未激活态（1.80dp 线性圆角大拇指，与 [io.github.suqi8.coui.kmp.icon.dualtone.Like] 成对）。 */
val COUIIcons.Line.Like: ImageVector
    get() = _like

private val _like: ImageVector by lazy {
    outlineVector(
        name = "Line.Like",
        paths = listOf(
            "M7.4,10.3V19.9H4.8C3.75,19.9 3.1,19.25 3.1,18.2V12C3.1,10.95 3.75,10.3 4.8,10.3H7.4Z",
            "M7.4,10.3L10.95,4.35C11.45,3.5 12.55,3.25 13.4,3.75C14.15,4.18 14.5,5.05 14.25,5.88" +
                "L13.35,9.1H18.1C19.75,9.1 20.9,10.28 20.72,11.92L20.02,17.65" +
                "C19.82,19.05 18.65,19.9 17.15,19.9H7.4",
        ),
    )
}

/** 点踩未激活态（1.80dp 线性圆角向下大拇指，与 [io.github.suqi8.coui.kmp.icon.dualtone.Dislike] 成对）。 */
val COUIIcons.Line.Dislike: ImageVector
    get() = _dislike

private val _dislike: ImageVector by lazy {
    outlineVector(
        name = "Line.Dislike",
        paths = listOf(
            "M16.6,13.7V4.1H19.2C20.25,4.1 20.9,4.75 20.9,5.8V12C20.9,13.05 20.25,13.7 19.2,13.7H16.6Z",
            "M16.6,13.7L13.05,19.65C12.55,20.5 11.45,20.75 10.6,20.25C9.85,19.82 9.5,18.95 9.75,18.12" +
                "L10.65,14.9H5.9C4.25,14.9 3.1,13.72 3.28,12.08L3.98,6.35" +
                "C4.18,4.95 5.35,4.1 6.85,4.1H16.6",
        ),
    )
}

/** 内置网页刷新（1.80dp 线性环形刷新箭头）。 */
val COUIIcons.Line.WebRefresh: ImageVector
    get() = _webRefresh

private val _webRefresh: ImageVector by lazy {
    outlineVector(name = "Line.WebRefresh", strokeWidth = UNIFIED_STROKE_WIDTH) {
        moveTo(20f, 12f)
        arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12f, 4f)
        arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 17.66f, 6.34f)
        lineTo(19.6f, 8.2f)
        moveTo(19.6f, 3.8f)
        lineTo(19.6f, 8.2f)
        lineTo(15.2f, 8.2f)
    }
}

/** 在浏览器中打开（1.80dp 线性单纬双经地球）。 */
val COUIIcons.Line.OpenInBrowser: ImageVector
    get() = _openInBrowser

private val _openInBrowser: ImageVector by lazy {
    outlineVector(name = "Line.OpenInBrowser", strokeWidth = UNIFIED_STROKE_WIDTH) {
        moveTo(21f, 12f)
        arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 3f, 12f)
        arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 21f, 12f)
        moveTo(3.4f, 12f)
        lineTo(20.6f, 12f)
        moveTo(12f, 3f)
        curveTo(14.5f, 5.6f, 15.8f, 8.7f, 15.8f, 12f)
        curveTo(15.8f, 15.3f, 14.5f, 18.4f, 12f, 21f)
        moveTo(12f, 3f)
        curveTo(9.5f, 5.6f, 8.2f, 8.7f, 8.2f, 12f)
        curveTo(8.2f, 15.3f, 9.5f, 18.4f, 12f, 21f)
    }
}

/** 搜索双列网格视图切换（2.0dp 线性四宫格）。 */
val COUIIcons.Line.SearchGridLayout: ImageVector
    get() = _searchGridLayout

private val _searchGridLayout: ImageVector by lazy {
    outlineVector(
        name = "Line.SearchGridLayout",
        strokeWidth = 2f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(4f, 4f)
        lineTo(10f, 4f)
        lineTo(10f, 10f)
        lineTo(4f, 10f)
        close()
        moveTo(14f, 4f)
        lineTo(20f, 4f)
        lineTo(20f, 10f)
        lineTo(14f, 10f)
        close()
        moveTo(4f, 14f)
        lineTo(10f, 14f)
        lineTo(10f, 20f)
        lineTo(4f, 20f)
        close()
        moveTo(14f, 14f)
        lineTo(20f, 14f)
        lineTo(20f, 20f)
        lineTo(14f, 20f)
        close()
    }
}

/** 搜索单列列表视图切换（2.0dp 线性三横条）。 */
val COUIIcons.Line.SearchListLayout: ImageVector
    get() = _searchListLayout

private val _searchListLayout: ImageVector by lazy {
    outlineVector(
        name = "Line.SearchListLayout",
        strokeWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Miter,
    ) {
        moveTo(4f, 6f)
        lineTo(20f, 6f)
        moveTo(4f, 12f)
        lineTo(20f, 12f)
        moveTo(4f, 18f)
        lineTo(20f, 18f)
    }
}

// ============================================================================
// Social, media & general linear icons
// ============================================================================

/** 转发：对向水平双箭头。 */
val COUIIcons.Line.Repost: ImageVector
    get() = _repost

private val _repost: ImageVector by lazy {
    outlineVector("Line.Repost") {
        moveTo(4.5f, 8.5f)
        horizontalLineTo(17f)
        moveTo(14f, 5.2f)
        lineTo(17.3f, 8.5f)
        lineTo(14f, 11.8f)
        moveTo(19.5f, 15.5f)
        horizontalLineTo(7f)
        moveTo(10f, 12.2f)
        lineTo(6.7f, 15.5f)
        lineTo(10f, 18.8f)
    }
}

/** 评论：圆角对话气泡轮廓。 */
val COUIIcons.Line.Comment: ImageVector
    get() = _comment

private val _comment: ImageVector by lazy {
    outlineVector(
        name = "Line.Comment",
        paths = listOf(
            "M6.2,4.4H17.8C19.55,4.4 20.6,5.45 20.6,7.2V14.4C20.6,16.15 19.55,17.2 17.8,17.2" +
                "H11.0L7.0,20.25C6.4,20.7 5.6,20.25 5.6,19.5V17.2C4.2,17.0 3.4,16.0 3.4,14.4" +
                "V7.2C3.4,5.45 4.45,4.4 6.2,4.4Z",
        ),
    )
}

/** 喜欢 / 红心轮廓（与 [io.github.suqi8.coui.kmp.icon.solid.HeartFill] 成对）。 */
val COUIIcons.Line.Heart: ImageVector
    get() = _heart

private val _heart: ImageVector by lazy {
    outlineVector("Line.Heart") {
        moveTo(12f, 20f)
        curveTo(10.4f, 18.6f, 3.5f, 14f, 3.5f, 9.3f)
        curveTo(3.5f, 6.6f, 5.6f, 4.5f, 8.2f, 4.5f)
        curveTo(9.7f, 4.5f, 11.1f, 5.3f, 12f, 6.6f)
        curveTo(12.9f, 5.3f, 14.3f, 4.5f, 15.8f, 4.5f)
        curveTo(18.4f, 4.5f, 20.5f, 6.6f, 20.5f, 9.3f)
        curveTo(20.5f, 14f, 13.6f, 18.6f, 12f, 20f)
        close()
    }
}

/** 锐角五角星轮廓（1.90dp 线宽，与 [io.github.suqi8.coui.kmp.icon.solid.StarFill] 成对）。 */
val COUIIcons.Line.Star: ImageVector
    get() = _star

private val _star: ImageVector by lazy {
    outlineVector("Line.Star") {
        moveTo(12f, 3.6f)
        lineTo(14.6f, 8.9f)
        lineTo(20.4f, 9.7f)
        lineTo(16.2f, 13.8f)
        lineTo(17.2f, 19.6f)
        lineTo(12f, 16.8f)
        lineTo(6.8f, 19.6f)
        lineTo(7.8f, 13.8f)
        lineTo(3.6f, 9.7f)
        lineTo(9.4f, 8.9f)
        close()
    }
}

/** 表情笑脸（1.80dp 线性轮廓）。 */
val COUIIcons.Line.Emoji: ImageVector
    get() = _emoji

private val _emoji: ImageVector by lazy {
    outlineVector(
        name = "Line.Emoji",
        paths = listOf(
            circlePath(12f, 12f, 8.6f),
            "M9.1,9.6V9.7",
            "M14.9,9.6V9.7",
            "M8.2,13.8C9.2,15.3 10.5,16.0 12,16.0C13.5,16.0 14.8,15.3 15.8,13.8",
        ),
    )
}

/** 提及 @ 符号（1.80dp 线性轮廓，居中且右下开口）。 */
val COUIIcons.Line.At: ImageVector
    get() = _at

private val _at: ImageVector by lazy {
    outlineVector(
        name = "Line.At",
        paths = listOf(
            circlePath(11.6f, 12.0f, 3.3f),
            "M14.9,9.0V13.4C14.9,15.0 16.0,15.8 17.5,15.8C19.2,15.8 20.4,14.4 20.4,12.0" +
                "A8.6,8.6 0 1,0 16.8,19.0",
        ),
    )
}

/** 话题斜体井号（1.80dp 线性轮廓）。 */
val COUIIcons.Line.Topic: ImageVector
    get() = _topic

private val _topic: ImageVector by lazy {
    outlineVector(
        name = "Line.Topic",
        paths = listOf(
            "M9.6,4.0L7.6,20.0",
            "M16.4,4.0L14.4,20.0",
            "M4.2,9.2H20.2",
            "M3.8,14.8H19.8",
        ),
    )
}

/** 超话前缀：双环螺旋钻石轮廓（1.65dp 线宽）。 */
val COUIIcons.Line.SuperTopic: ImageVector
    get() = _superTopic

private val _superTopic: ImageVector by lazy {
    outlineVector("Line.SuperTopic", strokeWidth = 1.65f) {
        moveTo(12.0f, 15.1f)
        lineTo(6.7f, 9.8f)
        lineTo(8.3f, 7.5f)
        lineTo(15.7f, 7.5f)
        lineTo(17.3f, 9.8f)
        lineTo(9.8f, 17.3f)
        lineTo(2.5f, 9.8f)
        lineTo(6.4f, 4.3f)
        lineTo(17.6f, 4.3f)
        lineTo(21.5f, 9.8f)
        lineTo(12.0f, 19.7f)
    }
}

/** 视频前缀：线性摄影机图标（1.65dp 线宽）。 */
val COUIIcons.Line.VideoCamera: ImageVector
    get() = _videoCamera

private val _videoCamera: ImageVector by lazy {
    outlineVector("Line.VideoCamera", strokeWidth = 1.65f) {
        moveTo(4.8f, 6.2f)
        horizontalLineTo(12.7f)
        curveTo(13.97f, 6.2f, 15.0f, 7.23f, 15.0f, 8.5f)
        verticalLineTo(15.5f)
        curveTo(15.0f, 16.77f, 13.97f, 17.8f, 12.7f, 17.8f)
        horizontalLineTo(4.8f)
        curveTo(3.53f, 17.8f, 2.5f, 16.77f, 2.5f, 15.5f)
        verticalLineTo(8.5f)
        curveTo(2.5f, 7.23f, 3.53f, 6.2f, 4.8f, 6.2f)
        close()
        moveTo(15.0f, 10.2f)
        lineTo(20.4f, 7.1f)
        curveTo(21.05f, 6.72f, 21.5f, 7.12f, 21.5f, 7.9f)
        verticalLineTo(16.1f)
        curveTo(21.5f, 16.88f, 21.05f, 17.28f, 20.4f, 16.9f)
        lineTo(15.0f, 13.8f)
    }
}

/** 投票 / 柱状统计（2.0dp 线性三竖条）。 */
val COUIIcons.Line.Poll: ImageVector
    get() = _poll

private val _poll: ImageVector by lazy {
    outlineVector("Line.Poll", strokeWidth = 2.0f) {
        moveTo(5f, 19f)
        lineTo(5f, 11f)
        moveTo(12f, 19f)
        lineTo(12f, 5f)
        moveTo(19f, 19f)
        lineTo(19f, 14f)
    }
}

/** 对勾（2.2dp 线性轮廓）。 */
val COUIIcons.Line.Check: ImageVector
    get() = _check

private val _check: ImageVector by lazy {
    outlineVector("Line.Check", strokeWidth = 2.2f) {
        moveTo(4.5f, 12.5f)
        lineTo(9.5f, 17.5f)
        lineTo(19.5f, 7.5f)
    }
}

/** 网页查看地球（1.45dp 细线经纬球，适配 Regular 顶栏图标视觉字重）。 */
val COUIIcons.Line.Globe: ImageVector
    get() = _globe

private val _globe: ImageVector by lazy {
    outlineVector("Line.Globe", strokeWidth = 1.45f) {
        moveTo(20.8f, 12f)
        curveTo(20.8f, 16.86f, 16.86f, 20.8f, 12f, 20.8f)
        curveTo(7.14f, 20.8f, 3.2f, 16.86f, 3.2f, 12f)
        curveTo(3.2f, 7.14f, 7.14f, 3.2f, 12f, 3.2f)
        curveTo(16.86f, 3.2f, 20.8f, 7.14f, 20.8f, 12f)
        close()
        moveTo(15.6f, 12f)
        curveTo(15.6f, 16.86f, 13.99f, 20.8f, 12f, 20.8f)
        curveTo(10.01f, 20.8f, 8.4f, 16.86f, 8.4f, 12f)
        curveTo(8.4f, 7.14f, 10.01f, 3.2f, 12f, 3.2f)
        curveTo(13.99f, 3.2f, 15.6f, 7.14f, 15.6f, 12f)
        close()
        moveTo(3.73f, 9f)
        horizontalLineTo(20.27f)
        moveTo(3.73f, 15f)
        horizontalLineTo(20.27f)
    }
}

/** 竖直向上箭头（2.0dp 线宽，用于列表排序等）。 */
val COUIIcons.Line.ArrowUp: ImageVector
    get() = _arrowUp

private val _arrowUp: ImageVector by lazy {
    outlineVector("Line.ArrowUp", strokeWidth = UNIFIED_STROKE_WIDTH) {
        moveTo(12f, 19.5f)
        lineTo(12f, 4.8f)
        moveTo(5.8f, 11f)
        lineTo(12f, 4.8f)
        lineTo(18.2f, 11f)
    }
}

/** 竖直向下箭头（1.80dp 线宽，[ArrowUp] 镜像）。 */
val COUIIcons.Line.ArrowDown: ImageVector
    get() = _arrowDown

private val _arrowDown: ImageVector by lazy {
    outlineVector("Line.ArrowDown", strokeWidth = UNIFIED_STROKE_WIDTH) {
        moveTo(12f, 4.5f)
        lineTo(12f, 19.2f)
        moveTo(5.8f, 13f)
        lineTo(12f, 19.2f)
        lineTo(18.2f, 13f)
    }
}

/** 紧凑向下尖角箭头（1.80dp 线宽，用于标题下拉触发器）。 */
val COUIIcons.Line.ChevronDown: ImageVector
    get() = _chevronDown

private val _chevronDown: ImageVector by lazy {
    outlineVector("Line.ChevronDown", strokeWidth = UNIFIED_STROKE_WIDTH) {
        moveTo(6.5f, 9.5f)
        lineTo(12f, 15f)
        lineTo(17.5f, 9.5f)
    }
}

/** 点赞大拇指（1.80dp 线性轮廓，袖口右墙在 8.6f，与 [io.github.suqi8.coui.kmp.icon.solid.ThumbUp] 成对）。 */
val COUIIcons.Line.ThumbUp: ImageVector
    get() = _thumbUp

private val _thumbUp: ImageVector by lazy {
    outlineVector(
        name = "Line.ThumbUp",
        paths = listOf(
            "M4.0,11.2C4.0,10.35 4.65,9.7 5.5,9.7H8.6V19.9H5.5C4.65,19.9 4.0,19.25 4.0,18.4Z",
            "M8.6,10.5L11.55,4.35C11.95,3.65 12.85,3.45 13.55,3.85" +
                "C14.18,4.22 14.48,4.95 14.25,5.68L13.4,9.15H18.0" +
                "C19.45,9.15 20.45,10.35 20.15,11.78L18.9,17.95" +
                "C18.6,19.12 17.6,19.9 16.4,19.9H8.6",
        ),
    )
}

/** 撰写 / 发出的评论（1.90dp 线性纸张与书写笔）。 */
val COUIIcons.Line.WriteComment: ImageVector
    get() = _writeComment

private val _writeComment: ImageVector by lazy {
    outlineVector("Line.WriteComment") {
        moveTo(15.2f, 8.2f)
        verticalLineTo(5.6f)
        curveTo(15.2f, 4.4f, 14.3f, 3.5f, 13.1f, 3.5f)
        horizontalLineTo(6.1f)
        curveTo(4.9f, 3.5f, 4.0f, 4.4f, 4.0f, 5.6f)
        verticalLineTo(18.4f)
        curveTo(4.0f, 19.6f, 4.9f, 20.5f, 6.1f, 20.5f)
        horizontalLineTo(13.1f)
        curveTo(14.3f, 20.5f, 15.2f, 19.6f, 15.2f, 18.4f)
        verticalLineTo(16.6f)
        moveTo(7.0f, 8.2f)
        horizontalLineTo(12.2f)
        moveTo(7.0f, 11.8f)
        horizontalLineTo(11.0f)
        moveTo(18.8f, 7.6f)
        lineTo(20.6f, 9.4f)
        lineTo(13.4f, 16.6f)
        lineTo(10.6f, 17.4f)
        lineTo(11.4f, 14.6f)
        close()
    }
}

/** 浏览历史（1.90dp 线性时钟）。 */
val COUIIcons.Line.History: ImageVector
    get() = _history

private val _history: ImageVector by lazy {
    outlineVector(
        name = "Line.History",
        paths = listOf(
            circlePath(12.0f, 12.0f, 8.6f),
            "M12.0,7.6V12.0L15.2,13.9",
        ),
    )
}

/** 附近 / 位置（1.90dp 线性水滴定位标）。 */
val COUIIcons.Line.Location: ImageVector
    get() = _location

private val _location: ImageVector by lazy {
    outlineVector("Line.Location") {
        moveTo(12.0f, 21.0f)
        curveTo(12.0f, 21.0f, 18.5f, 14.9f, 18.5f, 9.8f)
        curveTo(18.5f, 6.21f, 15.59f, 3.3f, 12.0f, 3.3f)
        curveTo(8.41f, 3.3f, 5.5f, 6.21f, 5.5f, 9.8f)
        curveTo(5.5f, 14.9f, 12.0f, 21.0f, 12.0f, 21.0f)
        close()
        moveTo(14.5f, 9.8f)
        curveTo(14.5f, 11.18f, 13.38f, 12.3f, 12.0f, 12.3f)
        curveTo(10.62f, 12.3f, 9.5f, 11.18f, 9.5f, 9.8f)
        curveTo(9.5f, 8.42f, 10.62f, 7.3f, 12.0f, 7.3f)
        curveTo(13.38f, 7.3f, 14.5f, 8.42f, 14.5f, 9.8f)
        close()
    }
}

/** 显示与交互调节（1.90dp 线性三行滑块）。 */
val COUIIcons.Line.Tune: ImageVector
    get() = _tune

private val _tune: ImageVector by lazy {
    outlineVector("Line.Tune") {
        moveTo(4.0f, 6.5f)
        horizontalLineTo(12.5f)
        moveTo(16.5f, 6.5f)
        horizontalLineTo(20.0f)
        moveTo(16.5f, 6.5f)
        curveTo(16.5f, 7.6f, 15.6f, 8.5f, 14.5f, 8.5f)
        curveTo(13.4f, 8.5f, 12.5f, 7.6f, 12.5f, 6.5f)
        curveTo(12.5f, 5.4f, 13.4f, 4.5f, 14.5f, 4.5f)
        curveTo(15.6f, 4.5f, 16.5f, 5.4f, 16.5f, 6.5f)
        close()
        moveTo(4.0f, 12.0f)
        horizontalLineTo(7.5f)
        moveTo(11.5f, 12.0f)
        horizontalLineTo(20.0f)
        moveTo(11.5f, 12.0f)
        curveTo(11.5f, 13.1f, 10.6f, 14.0f, 9.5f, 14.0f)
        curveTo(8.4f, 14.0f, 7.5f, 13.1f, 7.5f, 12.0f)
        curveTo(7.5f, 10.9f, 8.4f, 10.0f, 9.5f, 10.0f)
        curveTo(10.6f, 10.0f, 11.5f, 10.9f, 11.5f, 12.0f)
        close()
        moveTo(4.0f, 17.5f)
        horizontalLineTo(13.5f)
        moveTo(17.5f, 17.5f)
        horizontalLineTo(20.0f)
        moveTo(17.5f, 17.5f)
        curveTo(17.5f, 18.6f, 16.6f, 19.5f, 15.5f, 19.5f)
        curveTo(14.4f, 19.5f, 13.5f, 18.6f, 13.5f, 17.5f)
        curveTo(13.5f, 16.4f, 14.4f, 15.5f, 15.5f, 15.5f)
        curveTo(16.6f, 15.5f, 17.5f, 16.4f, 17.5f, 17.5f)
        close()
    }
}

/** 更新（1.90dp 线性圆环与向上箭头）。 */
val COUIIcons.Line.Update: ImageVector
    get() = _update

private val _update: ImageVector by lazy {
    outlineVector("Line.Update") {
        moveTo(20.0f, 12.0f)
        curveTo(20.0f, 16.42f, 16.42f, 20.0f, 12.0f, 20.0f)
        curveTo(7.58f, 20.0f, 4.0f, 16.42f, 4.0f, 12.0f)
        curveTo(4.0f, 7.58f, 7.58f, 4.0f, 12.0f, 4.0f)
        curveTo(16.42f, 4.0f, 20.0f, 7.58f, 20.0f, 12.0f)
        close()
        moveTo(12.0f, 15.6f)
        verticalLineTo(8.4f)
        moveTo(8.9f, 11.3f)
        lineTo(12.0f, 8.2f)
        lineTo(15.1f, 11.3f)
    }
}

/** 查看图片：圆角图片框 + 山峰 + 太阳（1.65dp 线宽）。 */
val COUIIcons.Line.Image: ImageVector
    get() = _image

private val _image: ImageVector by lazy {
    outlineVector("Line.Image", strokeWidth = 1.65f) {
        moveTo(5.8f, 4.4f)
        horizontalLineTo(18.2f)
        curveTo(19.64f, 4.4f, 20.8f, 5.56f, 20.8f, 7.0f)
        verticalLineTo(17.0f)
        curveTo(20.8f, 18.44f, 19.64f, 19.6f, 18.2f, 19.6f)
        horizontalLineTo(5.8f)
        curveTo(4.36f, 19.6f, 3.2f, 18.44f, 3.2f, 17.0f)
        verticalLineTo(7.0f)
        curveTo(3.2f, 5.56f, 4.36f, 4.4f, 5.8f, 4.4f)
        close()
        moveTo(3.6f, 16.5f)
        lineTo(8.8f, 11.4f)
        lineTo(13.2f, 15.6f)
        lineTo(16.0f, 12.9f)
        lineTo(20.5f, 17.2f)
        moveTo(17.0f, 8.7f)
        curveTo(17.0f, 9.47f, 16.37f, 10.1f, 15.6f, 10.1f)
        curveTo(14.83f, 10.1f, 14.2f, 9.47f, 14.2f, 8.7f)
        curveTo(14.2f, 7.93f, 14.83f, 7.3f, 15.6f, 7.3f)
        curveTo(16.37f, 7.3f, 17.0f, 7.93f, 17.0f, 8.7f)
        close()
    }
}

/** 微博正文前缀：眼睛与双波纹轮廓（1.65dp 线宽）。 */
val COUIIcons.Line.Weibo: ImageVector
    get() = _weibo

private val _weibo: ImageVector by lazy {
    outlineVector("Line.Weibo", strokeWidth = 1.65f) {
        moveTo(10.5f, 19.6f)
        curveTo(6.1f, 19.6f, 2.8f, 17.5f, 2.8f, 14.3f)
        curveTo(2.8f, 12.1f, 4.7f, 9.4f, 7.6f, 7.7f)
        curveTo(9.8f, 6.4f, 11.7f, 6.9f, 11.1f, 8.8f)
        curveTo(10.8f, 9.6f, 11.4f, 10.0f, 12.4f, 9.6f)
        curveTo(14.6f, 8.7f, 16.5f, 9.3f, 16.0f, 11.0f)
        curveTo(15.8f, 11.7f, 16.2f, 12.1f, 17.0f, 12.5f)
        curveTo(18.0f, 13.1f, 18.4f, 14.0f, 18.4f, 14.9f)
        curveTo(18.4f, 17.7f, 14.9f, 19.6f, 10.5f, 19.6f)
        close()
        moveTo(12.4f, 14.7f)
        curveTo(12.4f, 15.95f, 11.4f, 16.95f, 10.2f, 16.95f)
        curveTo(9.0f, 16.95f, 8.0f, 15.95f, 8.0f, 14.7f)
        curveTo(8.0f, 13.45f, 9.0f, 12.45f, 10.2f, 12.45f)
        curveTo(11.4f, 12.45f, 12.4f, 13.45f, 12.4f, 14.7f)
        close()
        moveTo(15.2f, 6.7f)
        curveTo(17.1f, 6.7f, 18.7f, 8.3f, 18.7f, 10.2f)
        moveTo(15.4f, 3.8f)
        curveTo(18.8f, 3.8f, 21.5f, 6.5f, 21.5f, 9.9f)
    }
}

/** 声音开启（实况图 / 媒体播放）：1.90dp 线性扬声器与双声波。 */
val COUIIcons.Line.VolumeOn: ImageVector
    get() = _volumeOn

private val _volumeOn: ImageVector by lazy {
    outlineVector("Line.VolumeOn") {
        moveTo(11.0f, 5.5f)
        lineTo(6.8f, 9.0f)
        horizontalLineTo(3.8f)
        verticalLineTo(15.0f)
        horizontalLineTo(6.8f)
        lineTo(11.0f, 18.5f)
        close()
        moveTo(14.8f, 8.8f)
        curveTo(16.2f, 10.2f, 16.2f, 13.8f, 14.8f, 15.2f)
        moveTo(17.6f, 6.2f)
        curveTo(20.1f, 9.1f, 20.1f, 14.9f, 17.6f, 17.8f)
    }
}

/** 静音（实况图 / 媒体播放）：1.90dp 线性扬声器与叉号。 */
val COUIIcons.Line.VolumeOff: ImageVector
    get() = _volumeOff

private val _volumeOff: ImageVector by lazy {
    outlineVector("Line.VolumeOff") {
        moveTo(11.0f, 5.5f)
        lineTo(6.8f, 9.0f)
        horizontalLineTo(3.8f)
        verticalLineTo(15.0f)
        horizontalLineTo(6.8f)
        lineTo(11.0f, 18.5f)
        close()
        moveTo(15.2f, 9.6f)
        lineTo(19.8f, 14.4f)
        moveTo(19.8f, 9.6f)
        lineTo(15.2f, 14.4f)
    }
}

/** 关注用户：人形轮廓 + 右侧加号。 */
val COUIIcons.Line.Follow: ImageVector
    get() = _follow

private val _follow: ImageVector by lazy {
    outlineVector("Line.Follow") {
        moveTo(9.5f, 4.5f)
        curveTo(11.32f, 4.5f, 12.8f, 5.98f, 12.8f, 7.8f)
        curveTo(12.8f, 9.62f, 11.32f, 11.1f, 9.5f, 11.1f)
        curveTo(7.68f, 11.1f, 6.2f, 9.62f, 6.2f, 7.8f)
        curveTo(6.2f, 5.98f, 7.68f, 4.5f, 9.5f, 4.5f)
        close()
        moveTo(3.5f, 19.5f)
        curveTo(3.5f, 16.0f, 6.1f, 13.8f, 9.5f, 13.8f)
        curveTo(12.9f, 13.8f, 15.5f, 16.0f, 15.5f, 19.5f)
        moveTo(18.5f, 8.8f)
        verticalLineTo(14.2f)
        moveTo(15.8f, 11.5f)
        horizontalLineTo(21.2f)
    }
}

/** 取消关注用户：人形轮廓 + 右侧减号。 */
val COUIIcons.Line.Unfollow: ImageVector
    get() = _unfollow

private val _unfollow: ImageVector by lazy {
    outlineVector("Line.Unfollow") {
        moveTo(9.5f, 4.5f)
        curveTo(11.32f, 4.5f, 12.8f, 5.98f, 12.8f, 7.8f)
        curveTo(12.8f, 9.62f, 11.32f, 11.1f, 9.5f, 11.1f)
        curveTo(7.68f, 11.1f, 6.2f, 9.62f, 6.2f, 7.8f)
        curveTo(6.2f, 5.98f, 7.68f, 4.5f, 9.5f, 4.5f)
        close()
        moveTo(3.5f, 19.5f)
        curveTo(3.5f, 16.0f, 6.1f, 13.8f, 9.5f, 13.8f)
        curveTo(12.9f, 13.8f, 15.5f, 16.0f, 15.5f, 19.5f)
        moveTo(15.8f, 11.5f)
        horizontalLineTo(21.2f)
    }
}

/** 应用内视频小窗：1.90dp 外框 + 右下角方角小窗。 */
val COUIIcons.Line.FloatingWindow: ImageVector
    get() = _floatingWindow

private val _floatingWindow: ImageVector by lazy {
    outlineVector("Line.FloatingWindow") {
        moveTo(4.5f, 5.2f)
        horizontalLineTo(19.5f)
        curveTo(20.4f, 5.2f, 21.0f, 5.8f, 21.0f, 6.7f)
        verticalLineTo(17.3f)
        curveTo(21.0f, 18.2f, 20.4f, 18.8f, 19.5f, 18.8f)
        horizontalLineTo(4.5f)
        curveTo(3.6f, 18.8f, 3.0f, 18.2f, 3.0f, 17.3f)
        verticalLineTo(6.7f)
        curveTo(3.0f, 5.8f, 3.6f, 5.2f, 4.5f, 5.2f)
        close()
        moveTo(12.6f, 11.6f)
        horizontalLineTo(18.2f)
        verticalLineTo(16.2f)
        horizontalLineTo(12.6f)
        close()
    }
}

/** 系统画中画：1.90dp 外框 + 指向右下角子窗的箭头。 */
val COUIIcons.Line.PictureInPicture: ImageVector
    get() = _pictureInPicture

private val _pictureInPicture: ImageVector by lazy {
    outlineVector("Line.PictureInPicture") {
        moveTo(19.0f, 10.6f)
        verticalLineTo(6.7f)
        curveTo(19.0f, 5.8f, 18.4f, 5.2f, 17.5f, 5.2f)
        horizontalLineTo(4.5f)
        curveTo(3.6f, 5.2f, 3.0f, 5.8f, 3.0f, 6.7f)
        verticalLineTo(17.3f)
        curveTo(3.0f, 18.2f, 3.6f, 18.8f, 4.5f, 18.8f)
        horizontalLineTo(10.0f)
        moveTo(13.0f, 13.0f)
        horizontalLineTo(20.5f)
        verticalLineTo(18.8f)
        horizontalLineTo(13.0f)
        close()
        moveTo(7.2f, 8.8f)
        lineTo(10.8f, 12.2f)
        moveTo(10.8f, 9.4f)
        verticalLineTo(12.2f)
        horizontalLineTo(8.0f)
    }
}

/** 还原全屏：左下与右上对角双向展开箭头（1.90dp 线宽）。 */
val COUIIcons.Line.ExpandFullscreen: ImageVector
    get() = _expandFullscreen

private val _expandFullscreen: ImageVector by lazy {
    outlineVector("Line.ExpandFullscreen") {
        moveTo(14.0f, 4.8f)
        horizontalLineTo(19.2f)
        verticalLineTo(10.0f)
        moveTo(19.2f, 4.8f)
        lineTo(13.4f, 10.6f)
        moveTo(10.0f, 19.2f)
        horizontalLineTo(4.8f)
        verticalLineTo(14.0f)
        moveTo(4.8f, 19.2f)
        lineTo(10.6f, 13.4f)
    }
}

/** 屏蔽 / 禁止：圆圈加斜杠。 */
val COUIIcons.Line.Block: ImageVector
    get() = _block

private val _block: ImageVector by lazy {
    outlineVector("Line.Block") {
        moveTo(12.0f, 3.8f)
        curveTo(16.53f, 3.8f, 20.2f, 7.47f, 20.2f, 12.0f)
        curveTo(20.2f, 16.53f, 16.53f, 20.2f, 12.0f, 20.2f)
        curveTo(7.47f, 20.2f, 3.8f, 16.53f, 3.8f, 12.0f)
        curveTo(3.8f, 7.47f, 7.47f, 3.8f, 12.0f, 3.8f)
        close()
        moveTo(6.3f, 6.3f)
        lineTo(17.7f, 17.7f)
    }
}

/** 书签轮廓（与 [io.github.suqi8.coui.kmp.icon.solid.BookmarkFill] 成对）。 */
val COUIIcons.Line.Bookmark: ImageVector
    get() = _bookmark

private val _bookmark: ImageVector by lazy {
    outlineVector("Line.Bookmark") {
        moveTo(6.4f, 4.2f)
        horizontalLineTo(17.6f)
        curveTo(18.5f, 4.2f, 19.1f, 4.8f, 19.1f, 5.7f)
        verticalLineTo(19.8f)
        lineTo(12.0f, 15.6f)
        lineTo(4.9f, 19.8f)
        verticalLineTo(5.7f)
        curveTo(4.9f, 4.8f, 5.5f, 4.2f, 6.4f, 4.2f)
        close()
    }
}

/** 云朵轮廓（与 [io.github.suqi8.coui.kmp.icon.solid.CloudFill] 成对）。 */
val COUIIcons.Line.Cloud: ImageVector
    get() = _cloud

private val _cloud: ImageVector by lazy {
    outlineVector("Line.Cloud") {
        moveTo(7.2f, 18.2f)
        horizontalLineTo(17.1f)
        curveTo(19.2f, 18.2f, 20.8f, 16.6f, 20.8f, 14.6f)
        curveTo(20.8f, 12.7f, 19.4f, 11.2f, 17.5f, 11.0f)
        curveTo(17.0f, 7.9f, 14.3f, 5.8f, 11.2f, 5.8f)
        curveTo(8.1f, 5.8f, 5.6f, 8.1f, 5.3f, 11.1f)
        curveTo(3.9f, 11.5f, 3.0f, 12.8f, 3.0f, 14.4f)
        curveTo(3.0f, 16.5f, 4.8f, 18.2f, 7.2f, 18.2f)
        close()
    }
}

/** Account circle outline (1.80dp ring with head and shoulders). */
val COUIIcons.Line.AccountCircle: ImageVector
    get() = _accountCircle

private val _accountCircle: ImageVector by lazy {
    outlineVector(
        name = "Line.AccountCircle",
        paths = listOf(
            circlePath(12.0f, 12.0f, 8.8f),
            circlePath(12.0f, 9.4f, 2.55f),
            "M7.25,18.55C7.85,15.85 9.7,14.45 12.0,14.45C14.3,14.45 16.15,15.85 16.75,18.55",
        ),
    )
}

/** Collapse fullscreen arrows (1.80dp diagonal inward arrows, paired with [ExpandFullscreen]). */
val COUIIcons.Line.CollapseFullscreen: ImageVector
    get() = _collapseFullscreen

private val _collapseFullscreen: ImageVector by lazy {
    outlineVector(
        name = "Line.CollapseFullscreen",
        paths = listOf(
            "M10.0,4.8H4.8V10.0",
            "M4.8,4.8L10.6,10.6",
            "M14.0,19.2H19.2V14.0",
            "M19.2,19.2L13.4,13.4",
        ),
    )
}

/** Phone model outline (1.80dp rounded handset with speaker bar). */
val COUIIcons.Line.PhoneModel: ImageVector
    get() = _phoneModel

private val _phoneModel: ImageVector by lazy {
    outlineVector(
        name = "Line.PhoneModel",
        paths = listOf(
            roundedRectPath(7.0f, 2.4f, 10.0f, 19.2f, 2.4f),
            "M10.2,5.4H13.8",
        ),
    )
}
