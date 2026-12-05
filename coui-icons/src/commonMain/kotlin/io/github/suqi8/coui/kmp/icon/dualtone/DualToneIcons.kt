// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.dualtone

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.DUAL_TONE_SECONDARY_ALPHA
import io.github.suqi8.coui.kmp.icon.internal.UNIFIED_STROKE_WIDTH
import io.github.suqi8.coui.kmp.icon.internal.VectorLayer
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.dualToneVector
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath

// ============================================================================
// ColorOS 17 dual-tone filled icons (24dp viewport, 0.38f secondary + 1f primary,
// EvenOdd negative-space cutouts so translucent layers never double-blend).
// ============================================================================

/** 账号管理 / 账号与内容：实心圆头 + 柔透肩部。 */
val COUIIcons.DualTone.Account: ImageVector
    get() = _account

private val _account: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Account",
        layers = listOf(
            VectorLayer(
                path = "M3.5,18.7C3.5,15.05 7.05,13.05 12.0,13.05C16.95,13.05 20.5,15.05 20.5,18.7" +
                    "C20.5,20.45 19.3,21.6 17.25,21.6H6.75C4.7,21.6 3.5,20.45 3.5,18.7Z",
                alpha = DUAL_TONE_SECONDARY_ALPHA,
            ),
            VectorLayer(path = circlePath(12f, 7.25f, 4.0f)),
        ),
    )
}

/** 外观与字号 / 个性化主题：圆润调色盘 + 三枚实心色点。 */
val COUIIcons.DualTone.Appearance: ImageVector
    get() = _appearance

private val _appearance: ImageVector by lazy {
    val paletteBody = "M12.0,2.7C17.45,2.7 21.3,6.45 21.3,11.35C21.3,13.65 19.65,14.85 17.5,14.85" +
        "C15.55,14.85 14.45,15.85 14.45,17.65C14.45,19.75 13.15,21.3 10.75,21.3" +
        "C5.95,21.3 2.7,17.25 2.7,12.0C2.7,6.65 6.75,2.7 12.0,2.7Z"
    val dots = circlePath(7.65f, 13.7f, 1.85f) +
        circlePath(9.35f, 8.15f, 1.85f) +
        circlePath(15.15f, 8.65f, 1.85f)
    dualToneVector(
        name = "DualTone.Appearance",
        layers = listOf(
            VectorLayer(path = paletteBody + dots, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = dots),
        ),
    )
}

/** 列表与浏览：圆角卡片 + 头部横条与两条点线列表。 */
val COUIIcons.DualTone.BrowseList: ImageVector
    get() = _browseList

private val _browseList: ImageVector by lazy {
    val card = roundedRectPath(3.6f, 2.8f, 16.8f, 18.4f, 4.2f)
    val fg = roundedRectPath(6.9f, 6.7f, 10.2f, 1.95f, 0.975f) +
        circlePath(7.9f, 12.0f, 1.0f) +
        roundedRectPath(10.45f, 11.025f, 6.65f, 1.95f, 0.975f) +
        circlePath(7.9f, 16.3f, 1.0f) +
        roundedRectPath(10.45f, 15.325f, 4.85f, 1.95f, 0.975f)
    dualToneVector(
        name = "DualTone.BrowseList",
        layers = listOf(
            VectorLayer(path = card + fg, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = fg),
        ),
    )
}

/** 关注与内容过滤：圆润盾牌 + 深 V 双瓣实心爱心。 */
val COUIIcons.DualTone.FollowShield: ImageVector
    get() = _followShield

private val _followShield: ImageVector by lazy {
    val shield = "M12.0,2.7C12.45,2.7 12.9,2.82 13.35,3.02L18.55,5.15" +
        "C19.58,5.58 20.2,6.52 20.2,7.65V12.35C20.2,16.55 16.95,19.45 12.9,21.15" +
        "C12.32,21.39 11.68,21.39 11.1,21.15C7.05,19.45 3.8,16.55 3.8,12.35V7.65" +
        "C3.8,6.52 4.42,5.58 5.45,5.15L10.65,3.02C11.1,2.82 11.55,2.7 12.0,2.7Z"
    val heart = "M12.0,9.55C11.48,8.4 10.55,7.85 9.55,7.85C8.2,7.85 7.25,8.9 7.25,10.3" +
        "C7.25,12.65 9.9,14.55 11.6,15.95C11.83,16.14 12.17,16.14 12.4,15.95" +
        "C14.1,14.55 16.75,12.65 16.75,10.3C16.75,8.9 15.8,7.85 14.45,7.85" +
        "C13.45,7.85 12.52,8.4 12.0,9.55Z"
    dualToneVector(
        name = "DualTone.FollowShield",
        layers = listOf(
            VectorLayer(path = shield + heart, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = heart),
        ),
    )
}

/** 交互与触感 / 显示与交互：三轨分段滑杆 + 实心滑块圆点。 */
val COUIIcons.DualTone.InteractionSliders: ImageVector
    get() = _interactionSliders

private val _interactionSliders: ImageVector by lazy {
    val tracks = roundedRectPath(3.2f, 5.2f, 8.2f, 2.0f, 1.0f) +
        roundedRectPath(18.6f, 5.2f, 2.2f, 2.0f, 1.0f) +
        roundedRectPath(3.2f, 11.0f, 2.2f, 2.0f, 1.0f) +
        roundedRectPath(12.6f, 11.0f, 8.2f, 2.0f, 1.0f) +
        roundedRectPath(3.2f, 16.8f, 7.2f, 2.0f, 1.0f) +
        roundedRectPath(17.6f, 16.8f, 3.2f, 2.0f, 1.0f)
    val knobs = circlePath(15.0f, 6.2f, 2.55f) +
        circlePath(9.0f, 12.0f, 2.55f) +
        circlePath(14.0f, 17.8f, 2.55f)
    dualToneVector(
        name = "DualTone.InteractionSliders",
        layers = listOf(
            VectorLayer(path = tracks, alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(path = knobs),
        ),
    )
}

/** 应用与更新：圆角方框底托 + 实心向上更新箭头。 */
val COUIIcons.DualTone.AppUpdate: ImageVector
    get() = _appUpdate

private val _appUpdate: ImageVector by lazy {
    val appBox = roundedRectPath(3.0f, 3.0f, 18.0f, 18.0f, 5.2f)
    val upArrow = "M12.0,7.05C12.32,7.05 12.62,7.18 12.84,7.41L16.2,10.78" +
        "C16.65,11.23 16.65,11.96 16.2,12.41C15.75,12.86 15.02,12.86 14.57,12.41" +
        "L13.15,10.99V16.95C13.15,17.59 12.64,18.1 12.0,18.1" +
        "C11.36,18.1 10.85,17.59 10.85,16.95V10.99L9.43,12.41" +
        "C8.98,12.86 8.25,12.86 7.8,12.41C7.35,11.96 7.35,11.23 7.8,10.78" +
        "L11.16,7.41C11.38,7.18 11.68,7.05 12.0,7.05Z"
    dualToneVector(
        name = "DualTone.AppUpdate",
        layers = listOf(
            VectorLayer(path = appBox + upArrow, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = upArrow),
        ),
    )
}

/** 协议与设备：柔透圆角机身 + 实心顶部听筒胶囊与底部横条。 */
val COUIIcons.DualTone.Device: ImageVector
    get() = _device

private val _device: ImageVector by lazy {
    val phoneBody = roundedRectPath(5.2f, 2.5f, 13.6f, 19.0f, 3.4f)
    val fg = roundedRectPath(9.6f, 5.1f, 4.8f, 1.6f, 0.8f) +
        roundedRectPath(8.9f, 17.4f, 6.2f, 1.6f, 0.8f)
    dualToneVector(
        name = "DualTone.Device",
        layers = listOf(
            VectorLayer(path = phoneBody + fg, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = fg),
        ),
    )
}

/** 关于 / 信息：圆盘底托 + 实心 i 字标。 */
val COUIIcons.DualTone.About: ImageVector
    get() = _about

private val _about: ImageVector by lazy {
    val fg = circlePath(12f, 7.55f, 1.3f) +
        roundedRectPath(10.85f, 10.45f, 2.3f, 6.95f, 1.15f)
    dualToneVector(
        name = "DualTone.About",
        layers = listOf(
            VectorLayer(path = circlePath(12f, 12f, 9.5f) + fg, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = fg),
        ),
    )
}

/** 动态 / 文稿列表：圆角文稿页 + 三行实心正文条。 */
val COUIIcons.DualTone.Statuses: ImageVector
    get() = _statuses

private val _statuses: ImageVector by lazy {
    val bars = roundedRectPath(7.3f, 7.1f, 9.4f, 1.9f, 0.95f) +
        roundedRectPath(7.3f, 11.05f, 9.4f, 1.9f, 0.95f) +
        roundedRectPath(7.3f, 15.0f, 6.2f, 1.9f, 0.95f)
    dualToneVector(
        name = "DualTone.Statuses",
        layers = listOf(
            VectorLayer(
                path = roundedRectPath(3.8f, 2.8f, 16.4f, 18.4f, 4.0f) + bars,
                alpha = DUAL_TONE_SECONDARY_ALPHA,
                evenOdd = true,
            ),
            VectorLayer(path = bars),
        ),
    )
}

/** 我的收藏 / 收藏夹：柔透文件夹 + 实心五角星。 */
val COUIIcons.DualTone.Favorites: ImageVector
    get() = _favorites

private val _favorites: ImageVector by lazy {
    val folder = "M2.5,7.2C2.5,5.1 4.1,3.5 6.2,3.5H9.1C10.15,3.5 11.1,4.02 11.68,4.88" +
        "L12.4,5.95H17.8C19.9,5.95 21.5,7.55 21.5,9.65V16.8C21.5,18.9 19.9,20.5 17.8,20.5" +
        "H6.2C4.1,20.5 2.5,18.9 2.5,16.8V7.2Z"
    val star = "M11.55,9.15C11.75,8.72 12.25,8.72 12.45,9.15L13.45,11.22L15.72,11.55" +
        "C16.18,11.62 16.36,12.18 16.03,12.5L14.39,14.1L14.78,16.36C14.86,16.82 14.38,17.16 13.97,16.95" +
        "L12,15.9L10.03,16.95C9.62,17.16 9.14,16.82 9.22,16.36L9.61,14.1L7.97,12.5" +
        "C7.64,12.18 7.82,11.62 8.28,11.55L10.55,11.22L11.55,9.15Z"
    dualToneVector(
        name = "DualTone.Favorites",
        layers = listOf(
            VectorLayer(path = folder + star, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = star),
        ),
    )
}

/** 我赞过的：柔透爱心底托 + 居中实心对勾。 */
val COUIIcons.DualTone.MyLikes: ImageVector
    get() = _myLikes

private val _myLikes: ImageVector by lazy {
    val heart = "M12.0,6.15C10.9,4.6 9.3,3.75 7.5,3.75C4.75,3.75 2.6,5.9 2.6,8.65" +
        "C2.6,13.2 7.45,17.0 11.1,19.75C11.63,20.15 12.37,20.15 12.9,19.75" +
        "C16.55,17.0 21.4,13.2 21.4,8.65C21.4,5.9 19.25,3.75 16.5,3.75" +
        "C14.7,3.75 13.1,4.6 12.0,6.15Z"
    val check = "M9.11,11.09L11.0,12.99L15.09,8.89A1.0,1.0 0 0,1 16.51,10.31" +
        "L11.71,15.11C11.32,15.5 10.68,15.5 10.29,15.11L7.69,12.51" +
        "A1.0,1.0 0 0,1 9.11,11.09Z"
    dualToneVector(
        name = "DualTone.MyLikes",
        layers = listOf(
            VectorLayer(path = heart + check, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = check),
        ),
    )
}

/** 收到的赞（紧凑列表入口版）：半透明袖口 + 实心拇指手掌。 */
val COUIIcons.DualTone.ReceivedLikes: ImageVector
    get() = _receivedLikes

private val _receivedLikes: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.ReceivedLikes",
        layers = listOf(
            VectorLayer(
                path = roundedRectPath(2.8f, 9.8f, 4.3f, 10.4f, 2.0f),
                alpha = DUAL_TONE_SECONDARY_ALPHA,
            ),
            VectorLayer(
                path = "M8.4,10.3C8.4,9.8 8.58,9.3 8.88,8.9L12.15,4.15" +
                    "C12.62,3.46 13.55,3.25 14.28,3.68C14.95,4.08 15.25,4.88 15.0,5.62L14.0,8.65H18.35" +
                    "C19.95,8.65 21.15,10.05 20.85,11.62L19.65,17.85C19.35,19.25 18.12,20.2 16.7,20.2" +
                    "H10.2C9.2,20.2 8.4,19.4 8.4,18.4V10.3Z",
            ),
        ),
    )
}

/** 收到的评论：半透明气泡 + 实心双条纹。 */
val COUIIcons.DualTone.ReceivedComments: ImageVector
    get() = _receivedComments

private val _receivedComments: ImageVector by lazy {
    val bars = roundedRectPath(6.8f, 7.9f, 10.4f, 1.95f, 0.975f) +
        roundedRectPath(6.8f, 11.75f, 7.2f, 1.95f, 0.975f)
    dualToneVector(
        name = "DualTone.ReceivedComments",
        layers = listOf(
            VectorLayer(
                path = "M6.6,3.2H17.4C20.0,3.2 21.4,4.6 21.4,7.2V14.0C21.4,16.6 20.0,18.0 17.4,18.0" +
                    "H10.2C9.1,18.0 8.5,18.18 7.6,18.82L4.65,20.92C3.5,21.74 2.6,21.12 2.6,19.72" +
                    "V7.2C2.6,4.6 4.0,3.2 6.6,3.2Z" + bars,
                alpha = DUAL_TONE_SECONDARY_ALPHA,
                evenOdd = true,
            ),
            VectorLayer(path = bars),
        ),
    )
}

/** 发出的评论：带缺口文稿页 + 实心斜笔。 */
val COUIIcons.DualTone.SentComments: ImageVector
    get() = _sentComments

private val _sentComments: ImageVector by lazy {
    val lines = roundedRectPath(5.7f, 6.9f, 6.2f, 1.85f, 0.925f) +
        roundedRectPath(5.7f, 10.4f, 4.3f, 1.85f, 0.925f)
    val sheetWithNotch = "M6.4,3.2H11.8A3.2,3.2 0 0,1 15.0,6.4V7.6" +
        "C15.0,8.1 14.8,8.58 14.45,8.93L9.8,13.58C9.42,13.96 9.15,14.43 9.0,14.94" +
        "L8.45,16.82C8.15,17.85 9.1,18.8 10.13,18.5L12.1,17.92" +
        "C12.6,17.77 13.06,17.5 13.43,17.13L14.15,16.41" +
        "C14.52,16.04 15.0,16.3 15.0,16.82V17.6A3.2,3.2 0 0,1 11.8,20.8" +
        "H6.4A3.2,3.2 0 0,1 3.2,17.6V6.4A3.2,3.2 0 0,1 6.4,3.2Z"
    val pen = "M18.55,6.55A1.485,1.485 0 0,1 20.65,8.65L13.1,16.2" +
        "L10.25,17.38C9.7,17.61 9.29,17.2 9.52,16.65L11.0,14.1L18.55,6.55Z"
    dualToneVector(
        name = "DualTone.SentComments",
        layers = listOf(
            VectorLayer(path = sheetWithNotch + lines, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = lines + pen),
        ),
    )
}

/** 草稿箱：带右上斜角缺口的圆角方框 + 实心编辑笔。 */
val COUIIcons.DualTone.Drafts: ImageVector
    get() = _drafts

private val _drafts: ImageVector by lazy {
    val boxWithNotch = "M7.2,5.4H13.7C14.25,5.4 14.52,6.06 14.14,6.45L10.3,10.29" +
        "C9.92,10.67 9.65,11.14 9.5,11.65L8.95,13.53C8.65,14.56 9.6,15.51 10.63,15.21" +
        "L12.6,14.63C13.1,14.48 13.56,14.21 13.93,13.84L17.55,10.22" +
        "C17.94,9.83 18.6,10.11 18.6,10.66V16.8A4.0,4.0 0 0,1 14.6,20.8" +
        "H7.2A4.0,4.0 0 0,1 3.2,16.8V9.4A4.0,4.0 0 0,1 7.2,5.4Z"
    val pencil = "M19.4,2.8A1.273,1.273 0 0,1 21.2,4.6L13.6,12.2" +
        "L10.45,13.5C9.88,13.74 9.46,13.32 9.7,12.75L11.8,10.4L19.4,2.8Z"
    dualToneVector(
        name = "DualTone.Drafts",
        layers = listOf(
            VectorLayer(path = boxWithNotch, alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(path = pencil),
        ),
    )
}

/** 浏览历史 / 观看历史：圆盘时钟 + 实心指针。 */
val COUIIcons.DualTone.History: ImageVector
    get() = _history

private val _history: ImageVector by lazy {
    val hands = "M12,7.2C12.55,7.2 13,7.65 13,8.2V11.58L15.8,13.28" +
        "C16.27,13.56 16.42,14.16 16.14,14.63C15.86,15.1 15.26,15.25 14.79,14.97" +
        "L11.5,12.98C11.19,12.79 11,12.46 11,12.1V8.2C11,7.65 11.45,7.2 12,7.2Z"
    dualToneVector(
        name = "DualTone.History",
        layers = listOf(
            VectorLayer(path = circlePath(12f, 12f, 9.5f) + hands, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = hands),
        ),
    )
}

/** 话题 / 超话：圆形衬底 + 实心井号。 */
val COUIIcons.DualTone.Topic: ImageVector
    get() = _topic

private val _topic: ImageVector by lazy {
    val hash = "M9.75,6.4C10.22,6.4 10.6,6.78 10.6,7.25V8.95H13.4V7.25" +
        "C13.4,6.78 13.78,6.4 14.25,6.4C14.72,6.4 15.1,6.78 15.1,7.25V8.95H16.75" +
        "C17.22,8.95 17.6,9.33 17.6,9.8C17.6,10.27 17.22,10.65 16.75,10.65H15.1V13.35H16.75" +
        "C17.22,13.35 17.6,13.73 17.6,14.2C17.6,14.67 17.22,15.05 16.75,15.05H15.1V16.75" +
        "C15.1,17.22 14.72,17.6 14.25,17.6C13.78,17.6 13.4,17.22 13.4,16.75V15.05H10.6V16.75" +
        "C10.6,17.22 10.22,17.6 9.75,17.6C9.28,17.6 8.9,17.22 8.9,16.75V15.05H7.25" +
        "C6.78,15.05 6.4,14.67 6.4,14.2C6.4,13.73 6.78,13.35 7.25,13.35H8.9V10.65H7.25" +
        "C6.78,10.65 6.4,10.27 6.4,9.8C6.4,9.33 6.78,8.95 7.25,8.95H8.9V7.25" +
        "C8.9,6.78 9.28,6.4 9.75,6.4Z" +
        "M10.6,10.65V13.35H13.4V10.65H10.6Z"
    dualToneVector(
        name = "DualTone.Topic",
        layers = listOf(
            VectorLayer(path = circlePath(12f, 12f, 9.5f) + hash, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = hash, evenOdd = true),
        ),
    )
}

/** 附近 / 定位：实心水滴定位标 + 柔透内圆点。 */
val COUIIcons.DualTone.Nearby: ImageVector
    get() = _nearby

private val _nearby: ImageVector by lazy {
    val pin = "M12.0,2.7C8.0,2.7 4.75,5.95 4.75,9.95C4.75,14.55 9.15,18.75 11.2,20.58" +
        "C11.65,20.98 12.35,20.98 12.8,20.58C14.85,18.75 19.25,14.55 19.25,9.95" +
        "C19.25,5.95 16.0,2.7 12.0,2.7Z"
    val dot = circlePath(12f, 9.9f, 3.25f)
    dualToneVector(
        name = "DualTone.Nearby",
        layers = listOf(
            VectorLayer(path = pin + dot, evenOdd = true),
            VectorLayer(path = dot, alpha = DUAL_TONE_SECONDARY_ALPHA),
        ),
    )
}

/** 信息流首页 / 首页设置：柔透房体轮廓 + 实心拱门。 */
val COUIIcons.DualTone.FeedHome: ImageVector
    get() = _feedHome

private val _feedHome: ImageVector by lazy {
    val houseWithDoor = "M2.4,11.1C2.4,9.5 2.98,8.7 4.22,7.66L10.08,2.74" +
        "C11.18,1.82 12.82,1.82 13.92,2.74L19.78,7.66C21.02,8.7 21.6,9.5 21.6,11.1" +
        "V17.6C21.6,20.2 20.2,21.6 17.6,21.6H15.3V16.4" +
        "C15.3,14.58 13.82,13.1 12.0,13.1C10.18,13.1 8.7,14.58 8.7,16.4V21.6" +
        "H6.4C3.8,21.6 2.4,20.2 2.4,17.6V11.1Z"
    val door = "M9.6,16.5C9.6,15.17 10.67,14.1 12.0,14.1" +
        "C13.33,14.1 14.4,15.17 14.4,16.5V21.6H9.6V16.5Z"
    dualToneVector(
        name = "DualTone.FeedHome",
        layers = listOf(
            VectorLayer(path = houseWithDoor, alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(path = door),
        ),
    )
}

/** 系统更新（圆形底托版）：圆盘衬底 + 实心向上箭头。 */
val COUIIcons.DualTone.UpdateCircle: ImageVector
    get() = _updateCircle

private val _updateCircle: ImageVector by lazy {
    val upArrow = "M12.0,6.8C12.32,6.8 12.62,6.93 12.84,7.16L16.55,10.88" +
        "C17.0,11.33 17.0,12.06 16.55,12.51C16.1,12.96 15.37,12.96 14.92,12.51" +
        "L13.15,10.74V16.25C13.15,16.89 12.64,17.4 12.0,17.4" +
        "C11.36,17.4 10.85,16.89 10.85,16.25V10.74L9.08,12.51" +
        "C8.63,12.96 7.9,12.96 7.45,12.51C7.0,12.06 7.0,11.33 7.45,10.88" +
        "L11.16,7.16C11.38,6.93 11.68,6.8 12.0,6.8Z"
    dualToneVector(
        name = "DualTone.UpdateCircle",
        layers = listOf(
            VectorLayer(path = circlePath(12f, 12f, 9.5f) + upArrow, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = upArrow),
        ),
    )
}

/** 稍后阅读：圆角书签底托 + 内嵌两条实心阅读指示线。 */
val COUIIcons.DualTone.ReadLater: ImageVector
    get() = _readLater

private val _readLater: ImageVector by lazy {
    val bookmark = "M6.2,3.6H17.8C18.9,3.6 19.6,4.35 19.6,5.5V20.0C19.6,20.55 19.0,20.9 18.55,20.6" +
        "L12.0,16.65L5.45,20.6C5.0,20.9 4.4,20.55 4.4,20.0V5.5C4.4,4.35 5.1,3.6 6.2,3.6Z"
    val bars = roundedRectPath(8.1f, 7.6f, 7.8f, 1.85f, 0.925f) +
        roundedRectPath(8.1f, 11.2f, 5.4f, 1.85f, 0.925f)
    dualToneVector(
        name = "DualTone.ReadLater",
        layers = listOf(
            VectorLayer(path = bookmark + bars, alpha = DUAL_TONE_SECONDARY_ALPHA, evenOdd = true),
            VectorLayer(path = bars),
        ),
    )
}

/** 设置 / 其他设置：六齿旋转对称齿轮 + 柔透内孔。 */
val COUIIcons.DualTone.SettingsGear: ImageVector
    get() = _settingsGear

private val _settingsGear: ImageVector by lazy {
    val gearOuter = "M9.226,5.302Q9.586,3.85 10.223,2.413Q12.0,1.9 13.777,2.413Q14.414,3.85 14.774,5.302" +
        "Q15.55,5.851 16.414,6.248Q17.851,5.834 19.414,5.668Q20.747,6.95 21.191,8.745" +
        "Q20.265,10.016 19.188,11.054Q19.1,12.0 19.188,12.946Q20.265,13.984 21.191,15.255" +
        "Q20.747,17.05 19.414,18.332Q17.851,18.166 16.414,17.752Q15.55,18.149 14.774,18.698" +
        "Q14.414,20.15 13.777,21.587Q12.0,22.1 10.223,21.587Q9.586,20.15 9.226,18.698" +
        "Q8.45,18.149 7.586,17.752Q6.149,18.166 4.586,18.332Q3.253,17.05 2.809,15.255" +
        "Q3.735,13.984 4.812,12.946Q4.9,12.0 4.812,11.054Q3.735,10.016 2.809,8.745" +
        "Q3.253,6.95 4.586,5.668Q6.149,5.834 7.586,6.248Q8.45,5.851 9.226,5.302Z"
    val hole = circlePath(12f, 12f, 3.85f)
    dualToneVector(
        name = "DualTone.SettingsGear",
        layers = listOf(
            VectorLayer(path = gearOuter + hole, evenOdd = true),
            VectorLayer(path = hole, alpha = 0.34f),
        ),
    )
}

/** 消息中心 / 私信：柔透信封体 + 实心封盖。 */
val COUIIcons.DualTone.Message: ImageVector
    get() = _message

private val _message: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Message",
        layers = listOf(
            VectorLayer(path = roundedRectPath(2.4f, 4.6f, 19.2f, 14.8f, 4.0f), alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(
                path = "M3.2,6.8C3.65,5.45 4.92,4.6 6.4,4.6H17.6C19.08,4.6 20.35,5.45 20.8,6.8" +
                    "L13.3,12.25C12.52,12.82 11.48,12.82 10.7,12.25L3.2,6.8Z",
            ),
        ),
    )
}

/** 稍后再看（视频队列）：柔透圆角屏幕 + 实心竖条与播放三角。 */
val COUIIcons.DualTone.WatchLater: ImageVector
    get() = _watchLater

private val _watchLater: ImageVector by lazy {
    val bar = roundedRectPath(6.5f, 8.4f, 2.0f, 7.2f, 1.0f)
    val play = "M10.2,9.15C10.2,8.42 11.0,7.98 11.62,8.36L16.35,11.2" +
        "C16.96,11.57 16.96,12.43 16.35,12.8L11.62,15.64C11.0,16.02 10.2,15.58 10.2,14.85V9.15Z"
    dualToneVector(
        name = "DualTone.WatchLater",
        layers = listOf(
            VectorLayer(
                path = roundedRectPath(2.6f, 4.2f, 18.8f, 15.6f, 4.4f) + bar + play,
                alpha = DUAL_TONE_SECONDARY_ALPHA,
                evenOdd = true,
            ),
            VectorLayer(path = bar + play),
        ),
    )
}

/** 离线缓存 / 下载已激活态：柔透托盘 + 实心向下箭头。 */
val COUIIcons.DualTone.Downloads: ImageVector
    get() = _downloads

private val _downloads: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Downloads",
        layers = listOf(
            VectorLayer(path = roundedRectPath(3.1f, 15.2f, 17.8f, 5.6f, 2.6f), alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(
                path = "M12,2.6C12.62,2.6 13.12,3.1 13.12,3.72V11.05L15.45,8.72" +
                    "C15.88,8.28 16.6,8.28 17.03,8.72C17.46,9.15 17.46,9.86 17.03,10.3" +
                    "L12.78,14.55C12.35,14.98 11.65,14.98 11.22,14.55L6.97,10.3" +
                    "C6.54,9.86 6.54,9.15 6.97,8.72C7.4,8.28 8.12,8.28 8.55,8.72" +
                    "L10.88,11.05V3.72C10.88,3.1 11.38,2.6 12,2.6Z",
            ),
        ),
    )
}

/** 追番 / 电视节目：双天线 + 柔透电视机身 + 实心播放三角。 */
val COUIIcons.DualTone.Bangumi: ImageVector
    get() = _bangumi

private val _bangumi: ImageVector by lazy {
    val play = "M10.1,10.7C10.1,10.02 10.85,9.6 11.43,9.96L15.65,12.56" +
        "C16.21,12.91 16.21,13.71 15.65,14.06L11.43,16.66C10.85,17.02 10.1,16.6 10.1,15.92V10.7Z"
    dualToneVector(
        name = "DualTone.Bangumi",
        layers = listOf(
            VectorLayer(path = "M7.8,3.2L10.0,5.3M16.2,3.2L14.0,5.3", strokeWidth = UNIFIED_STROKE_WIDTH),
            VectorLayer(
                path = roundedRectPath(2.6f, 6.2f, 18.8f, 14.2f, 4.2f) + play,
                alpha = DUAL_TONE_SECONDARY_ALPHA,
                evenOdd = true,
            ),
            VectorLayer(path = play),
        ),
    )
}

/** 关注列表 / 好友：柔透后景人物 + 实心前景人物。 */
val COUIIcons.DualTone.Following: ImageVector
    get() = _following

private val _following: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Following",
        layers = listOf(
            VectorLayer(
                path = circlePath(15.8f, 8.2f, 2.9f) +
                    "M14.2,13.6C17.8,13.6 21.2,15.1 21.2,18.0C21.2,19.3 20.3,20.1 18.8,20.1H15.2Z",
                alpha = DUAL_TONE_SECONDARY_ALPHA,
            ),
            VectorLayer(
                path = circlePath(9.2f, 7.6f, 3.6f) +
                    "M2.6,18.2C2.6,14.8 5.6,13.1 9.2,13.1C12.8,13.1 15.8,14.8 15.8,18.2" +
                    "C15.8,19.8 14.7,20.8 12.9,20.8H5.5C3.7,20.8 2.6,19.8 2.6,18.2Z",
            ),
        ),
    )
}

/** 切换账号：双色对向水平切换箭头。 */
val COUIIcons.DualTone.SwitchAccount: ImageVector
    get() = _switchAccount

private val _switchAccount: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.SwitchAccount",
        layers = listOf(
            VectorLayer(
                path = "M19.5,15.0H9.6V13.1C9.6,12.35 8.72,11.95 8.15,12.45L4.2,15.45" +
                    "C3.72,15.82 3.72,16.58 4.2,16.95L8.15,19.95C8.72,20.45 9.6,20.05 9.6,19.3V17.4H19.5" +
                    "C20.16,17.4 20.7,16.86 20.7,16.2C20.7,15.54 20.16,15.0 19.5,15.0Z",
                alpha = DUAL_TONE_SECONDARY_ALPHA,
            ),
            VectorLayer(
                path = "M4.5,6.6H14.4V4.7C14.4,3.95 15.28,3.55 15.85,4.05L19.8,7.05" +
                    "C20.28,7.42 20.28,8.18 19.8,8.55L15.85,11.55C15.28,12.05 14.4,11.65 14.4,10.9V9.0H4.5" +
                    "C3.84,9.0 3.3,8.46 3.3,7.8C3.3,7.14 3.84,6.6 4.5,6.6Z",
            ),
        ),
    )
}

/** 退出登录：柔透门框 + 实心向外退出箭头。 */
val COUIIcons.DualTone.Logout: ImageVector
    get() = _logout

private val _logout: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Logout",
        layers = listOf(
            VectorLayer(path = roundedRectPath(3.2f, 3.4f, 10.4f, 17.2f, 3.6f), alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(
                path = "M9.0,10.8H16.2V8.5C16.2,7.75 17.08,7.35 17.65,7.85L20.9,11.15" +
                    "C21.35,11.62 21.35,12.38 20.9,12.85L17.65,16.15C17.08,16.65 16.2,16.25 16.2,15.5" +
                    "V13.2H9.0C8.34,13.2 7.8,12.66 7.8,12.0C7.8,11.34 8.34,10.8 9.0,10.8Z",
            ),
        ),
    )
}

/** 收藏激活态：圆润实心五角星 + 右上柔透星光圆点。 */
val COUIIcons.DualTone.Star: ImageVector
    get() = _star

private val _star: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Star",
        layers = listOf(
            VectorLayer(
                path = "M11.02,3.18C11.42,2.35 12.58,2.35 12.98,3.18L15.15,7.66" +
                    "C15.31,7.99 15.62,8.22 15.98,8.28L20.88,9.01C21.78,9.14 22.14,10.25 21.48,10.89" +
                    "L17.94,14.37C17.68,14.62 17.56,14.99 17.62,15.35L18.46,20.25" +
                    "C18.61,21.15 17.66,21.84 16.86,21.42L12.5,19.11C12.18,18.94 11.82,18.94 11.5,19.11" +
                    "L7.14,21.42C6.34,21.84 5.39,21.15 5.54,20.25L6.38,15.35" +
                    "C6.44,14.99 6.32,14.62 6.06,14.37L2.52,10.89C1.86,10.25 2.22,9.14 3.12,9.01" +
                    "L8.02,8.28C8.38,8.22 8.69,7.99 8.85,7.66L11.02,3.18Z",
            ),
            VectorLayer(path = circlePath(18.8f, 4.8f, 2.1f), alpha = DUAL_TONE_SECONDARY_ALPHA),
        ),
    )
}

/** 投币激活态：柔透外环光晕 + 实心硬币与镂空 B 字。 */
val COUIIcons.DualTone.Coin: ImageVector
    get() = _coin

private val _coin: ImageVector by lazy {
    val coinHalo = circlePath(12f, 12f, 9.7f) + circlePath(12f, 12f, 8.2f)
    val coinBodyAndB = circlePath(12f, 12f, 8.2f) +
        "M8.95,7.45H12.45C13.98,7.45 14.98,8.32 14.98,9.68C14.98,10.58 14.48,11.25 13.72,11.58" +
        "C14.72,11.9 15.35,12.7 15.35,13.85C15.35,15.48 14.2,16.58 12.45,16.58H8.95V7.45Z" +
        "M10.72,9.02V10.95H12.22C12.88,10.95 13.3,10.58 13.3,9.98C13.3,9.38 12.88,9.02 12.22,9.02H10.72Z" +
        "M10.72,12.48V14.88H12.42C13.18,14.88 13.65,14.45 13.65,13.68" +
        "C13.65,12.92 13.18,12.48 12.42,12.48H10.72Z"
    dualToneVector(
        name = "DualTone.Coin",
        layers = listOf(
            VectorLayer(path = coinHalo, alpha = 0.28f, evenOdd = true),
            VectorLayer(path = coinBodyAndB, evenOdd = true),
        ),
    )
}

/** 点赞激活态（操作栏/评论大尺寸版）：柔透袖口 + 实心大拇指手掌。 */
val COUIIcons.DualTone.Like: ImageVector
    get() = _like

private val _like: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Like",
        layers = listOf(
            VectorLayer(path = roundedRectPath(2.2f, 9.8f, 4.5f, 11.0f, 1.7f), alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(
                path = "M8.3,10.1L11.55,3.85C12.05,2.9 13.25,2.62 14.15,3.18" +
                    "C14.95,3.68 15.32,4.65 15.02,5.55L13.92,8.95H18.45" +
                    "C20.42,8.95 21.85,10.42 21.58,12.38L20.82,17.95" +
                    "C20.56,19.68 19.15,20.8 17.4,20.8H10.2C8.95,20.8 8.3,20.15 8.3,18.9V10.1Z",
            ),
        ),
    )
}

/** 点踩激活态：柔透袖口 + 实心向下大拇指手掌。 */
val COUIIcons.DualTone.Dislike: ImageVector
    get() = _dislike

private val _dislike: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.Dislike",
        layers = listOf(
            VectorLayer(path = roundedRectPath(17.3f, 3.2f, 4.5f, 11.0f, 1.7f), alpha = DUAL_TONE_SECONDARY_ALPHA),
            VectorLayer(
                path = "M15.7,13.9L12.45,20.15C11.95,21.1 10.75,21.38 9.85,20.82" +
                    "C9.05,20.32 8.68,19.35 8.98,18.45L10.08,15.05H5.55" +
                    "C3.58,15.05 2.15,13.58 2.42,11.62L3.18,6.05" +
                    "C3.44,4.32 4.85,3.2 6.6,3.2H13.8C15.05,3.2 15.7,3.85 15.7,5.1V13.9Z",
            ),
        ),
    )
}

/** 统计信息浮窗激活态：线性外框屏幕 + 右下角实心悬浮小窗。 */
val COUIIcons.DualTone.FloatingWindowActive: ImageVector
    get() = _floatingWindowActive

private val _floatingWindowActive: ImageVector by lazy {
    dualToneVector(
        name = "DualTone.FloatingWindowActive",
        layers = listOf(
            VectorLayer(
                path = roundedRectPath(3.6f, 4.8f, 16.8f, 14.4f, 3.2f),
                strokeWidth = UNIFIED_STROKE_WIDTH,
            ),
            VectorLayer(
                path = roundedRectPath(10.4f, 10.6f, 7.2f, 5.8f, 1.6f),
            ),
        ),
    )
}
