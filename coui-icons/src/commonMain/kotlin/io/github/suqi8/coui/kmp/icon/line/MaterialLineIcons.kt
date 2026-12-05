// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.line

import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.solidVector
import io.github.suqi8.coui.kmp.icon.internal.symbolVector

// ============================================================================
// Material Icons / Material Symbols outlined & linear glyphs (Apache-2.0).
// ============================================================================

/** Material 风格线性点赞（与 [io.github.suqi8.coui.kmp.icon.solid.MaterialThumbUp] 成对）。 */
val COUIIcons.Line.MaterialThumbUp: ImageVector
    get() = _materialThumbUp

private val _materialThumbUp: ImageVector by lazy {
    solidVector(
        name = "Line.MaterialThumbUp",
        path = "M9,21h9c0.83,0 1.54,-0.5 1.84,-1.22l3.02,-7.05c0.09,-0.23 0.14,-0.47 0.14,-0.73v-2c0,-1.1 " +
            "-0.9,-2 -2,-2h-6.31l0.95,-4.57 0.03,-0.32c0,-0.41 -0.17,-0.79 -0.44,-1.06L14.17,1 7.58,7.59C7.22," +
            "7.95 7,8.45 7,9v10c0,1.1 0.9,2 2,2zM9,9l4.34,-4.34L12,10h9v2l-3,7H9V9zM1,9h4v12H1z",
    )
}

/** Material 风格线性对话气泡。 */
val COUIIcons.Line.ChatBubble: ImageVector
    get() = _chatBubble

private val _chatBubble: ImageVector by lazy {
    solidVector(
        name = "Line.ChatBubble",
        path = "M20,2L4,2c-1.1,0 -2,0.9 -2,2v18l4,-4h14c1.1,0 2,-0.9 2,-2L22,4c0,-1.1 -0.9,-2 -2,-2zM20,16L6,16l-2,2L4,4h16v12z",
    )
}

/** Material 风格线性手机机身。 */
val COUIIcons.Line.Smartphone: ImageVector
    get() = _smartphone

private val _smartphone: ImageVector by lazy {
    solidVector(
        name = "Line.Smartphone",
        path = "M17,1.01L7,1c-1.1,0 -2,0.9 -2,2v18c0,1.1 0.9,2 2,2h10c1.1,0 2,-0.9 2,-2V3c0,-1.1 -0.9,-1.99 -2,-1.99zM17,19H7V5h10v14z",
    )
}

/** Material 风格笑脸表情（mood / emoji_emotions，用于评论输入框工具栏）。 */
val COUIIcons.Line.EmojiMood: ImageVector
    get() = _emojiMood

private val _emojiMood: ImageVector by lazy {
    solidVector(
        name = "Line.EmojiMood",
        path = "M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2z" +
            "M12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8z" +
            "M15.5,11c0.83,0 1.5,-0.67 1.5,-1.5S16.33,8 15.5,8 14,8.67 14,9.5s0.67,1.5 1.5,1.5z" +
            "M8.5,11c0.83,0 1.5,-0.67 1.5,-1.5S9.33,8 8.5,8 7,8.67 7,9.5 7.67,11 8.5,11z" +
            "M12,17.5c2.33,0 4.31,-1.46 5.11,-3.5H6.89c0.8,2.04 2.78,3.5 5.11,3.5z",
    )
}

/** Material Symbols 线性首页（960 网格，与 [io.github.suqi8.coui.kmp.icon.solid.MaterialHome] 成对）。 */
val COUIIcons.Line.MaterialHome: ImageVector
    get() = _materialHome

private val _materialHome: ImageVector by lazy {
    symbolVector(
        name = "Line.MaterialHome",
        path = "M240-200h120v-200q0-17 11.5-28.5T400-440h160q17 0 28.5 11.5T600-400v200h120v-360L480-740 240-560v360Zm-80 " +
            "0v-360q0-19 8.5-36t23.5-28l240-180q21-16 48-16t48 16l240 180q15 11 23.5 28t8.5 36v360q0 33-23.5 " +
            "56.5T720-120H560q-17 0-28.5-11.5T520-160v-200h-80v200q0 17-11.5 28.5T400-120H240q-33 0-56.5-23.5T160-200Zm320-270Z",
    )
}

/** Material Symbols 线性人物（960 网格，与 [io.github.suqi8.coui.kmp.icon.solid.MaterialPerson] 成对）。 */
val COUIIcons.Line.MaterialPerson: ImageVector
    get() = _materialPerson

private val _materialPerson: ImageVector by lazy {
    symbolVector(
        name = "Line.MaterialPerson",
        path = "M480-480q-66 0-113-47t-47-113q0-66 47-113t113-47q66 0 113 47t47 113q0 66-47 113t-113 47ZM160-240v-32q0-34 " +
            "17.5-62.5T224-378q62-31 126-46.5T480-440q66 0 130 15.5T736-378q29 15 46.5 43.5T800-272v32q0 33-23.5 " +
            "56.5T720-160H240q-33 0-56.5-23.5T160-240Zm80 0h480v-32q0-11-5.5-20T700-306q-54-27-109-40.5T480-360q-56 " +
            "0-111 13.5T260-306q-9 5-14.5 14t-5.5 20v32Zm240-320q33 0 56.5-23.5T560-640q0-33-23.5-56.5T480-720q-33 " +
            "0-56.5 23.5T400-640q0 33 23.5 56.5T480-560Zm0-80Zm0 400Z",
    )
}

/** Material 风格正体井号标签（#）。 */
val COUIIcons.Line.Tag: ImageVector
    get() = _tag

private val _tag: ImageVector by lazy {
    solidVector(
        name = "Line.Tag",
        path = "M20,10V8h-4V4h-2v4h-4V4H8v4H4v2h4v4H4v2h4v4h2v-4h4v4h2v-4h4v-2h-4v-4H20zM14,14h-4v-4h4V14z",
    )
}

/** Material 风格 @ 艾特符号（alternate_email）。 */
val COUIIcons.Line.AlternateEmail: ImageVector
    get() = _alternateEmail

private val _alternateEmail: ImageVector by lazy {
    solidVector(
        name = "Line.AlternateEmail",
        path = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10h5v-2h-5c-4.34,0 -8,-3.66 -8,-8s3.66,-8 8,-8 " +
            "8,3.66 8,8v1.43c0,0.79 -0.71,1.57 -1.5,1.57s-1.5,-0.78 -1.5,-1.57V12c0,-2.76 -2.24,-5 " +
            "-5,-5s-5,2.24 -5,5 2.24,5 5,5c1.38,0 2.64,-0.56 3.54,-1.47 0.65,0.89 1.77,1.47 2.96,1.47 " +
            "1.97,0 3.5,-1.6 3.5,-3.57V12c0,-5.52 -4.48,-10 -10,-10zM12,15c-1.66,0 -3,-1.34 -3,-3 " +
            "s1.34,-3 3,-3 3,1.34 3,3 -1.34,3 -3,3z",
    )
}

/** Material 风格对角展开全屏箭头（open_in_full）。 */
val COUIIcons.Line.OpenInFull: ImageVector
    get() = _openInFull

private val _openInFull: ImageVector by lazy {
    solidVector(
        name = "Line.OpenInFull",
        path = "M21,11V3h-8l3.29,3.29l-10,10L3,13v8h8l-3.29,-3.29l10,-10L21,11z",
    )
}

/** Material 风格对角收起全屏箭头（close_fullscreen）。 */
val COUIIcons.Line.CloseFullscreen: ImageVector
    get() = _closeFullscreen

private val _closeFullscreen: ImageVector by lazy {
    solidVector(
        name = "Line.CloseFullscreen",
        path = "M22,3.41L17.71,7.71L20,10h-6V4l2.29,2.29L20.59,2L22,3.41z" +
            "M2,20.59L6.29,16.29L4,14h6v6l-2.29,-2.29L3.41,22L2,20.59z",
    )
}

/** Material 风格画中画（picture_in_picture_alt）。 */
val COUIIcons.Line.Pip: ImageVector
    get() = _pip

private val _pip: ImageVector by lazy {
    solidVector(
        name = "Line.Pip",
        path = "M19,11h-8v6h8v-6zM23,19V5c0,-1.1 -0.9,-2 -2,-2H3C1.9,3 1,3.9 1,5v14c0,1.1 " +
            "0.9,2 2,2h18c1.1,0 2,-0.9 2,-2zM21,19.01H3V4.98h18V19.01z",
    )
}

/** Material 风格线性通知铃铛。 */
val COUIIcons.Line.Bell: ImageVector
    get() = _bell

private val _bell: ImageVector by lazy {
    solidVector(
        name = "Line.Bell",
        path = "M12,22c1.1,0 2,-0.9 2,-2h-4c0,1.1 0.9,2 2,2zm6,-6v-5c0,-3.07 -1.63,-5.64 -4.5,-6.32V4c0,-0.83 -0.67,-1.5 -1.5,-1.5s-1.5,0.67 -1.5,1.5v0.68C7.64,5.36 6,7.92 6,11v5l-2,2v1h16v-1l-2,-2zm-2,1H8v-6c0,-2.48 1.51,-4.5 4,-4.5s4,2.02 4,4.5v6z",
    )
}

/** Material 风格线性信封（mail_outline）。 */
val COUIIcons.Line.Mail: ImageVector
    get() = _mail

private val _mail: ImageVector by lazy {
    solidVector(
        name = "Line.Mail",
        path = "M20,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2zm0,14H4V8l8,5 8,-5v10zm-8,-7L4,6h16l-8,5z",
    )
}

/** 弹幕量统计（Material subtitles_outlined）。 */
val COUIIcons.Line.DanmakuStat: ImageVector
    get() = _danmakuStat

private val _danmakuStat: ImageVector by lazy {
    solidVector(
        name = "Line.DanmakuStat",
        path = "M20,4H4c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2zm0,14H4V6h16v12zM6,10h2v2H6zm0,4h8v2H6zm10,0h2v2h-2zm-6,-4h8v2h-8z",
    )
}

/** 四角括号全屏（绕中心放大对齐 2.2..21.8 COUI 视觉框）。 */
val COUIIcons.Line.Fullscreen: ImageVector
    get() = _fullscreen

private val _fullscreen: ImageVector by lazy {
    solidVector(
        name = "Line.Fullscreen",
        path = "M5,14.8H2.2v7h7v-2.8H5v-4.2zM2.2,9.2h2.8V5h4.2V2.2H2.2v7z" +
            "M19,19h-4.2v2.8h7v-7h-2.8v4.2zM14.8,2.2v2.8h4.2v4.2h2.8V2.2h-5.6z",
    )
}

/** 四角括号退出全屏（绕中心放大对齐 2.2..21.8 COUI 视觉框）。 */
val COUIIcons.Line.FullscreenExit: ImageVector
    get() = _fullscreenExit

private val _fullscreenExit: ImageVector by lazy {
    solidVector(
        name = "Line.FullscreenExit",
        path = "M2.2,17.6h4.2v4.2h2.8v-7H2.2v2.8zM6.4,6.4H2.2v2.8h7V2.2H6.4v4.2z" +
            "M14.8,21.8h2.8v-4.2h4.2v-2.8h-7v7zM17.6,6.4V2.2h-2.8v7h7V6.4h-4.2z",
    )
}
