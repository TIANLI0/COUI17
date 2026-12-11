// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package io.github.suqi8.coui.kmp.icon.solid

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.internal.NavFeedShape
import io.github.suqi8.coui.kmp.icon.internal.NavMessagesShape
import io.github.suqi8.coui.kmp.icon.internal.NavProfileShape
import io.github.suqi8.coui.kmp.icon.internal.VectorLayer
import io.github.suqi8.coui.kmp.icon.internal.circlePath
import io.github.suqi8.coui.kmp.icon.internal.dualToneVector
import io.github.suqi8.coui.kmp.icon.internal.roundedRectPath
import io.github.suqi8.coui.kmp.icon.internal.solidVector
import io.github.suqi8.coui.kmp.icon.internal.symbolVector

// ============================================================================
// Bottom navigation solid filled icons
// ============================================================================

/** 底栏首页选中态（纯实心房子，与 [io.github.suqi8.coui.kmp.icon.line.NavHome] 成对）。 */
val COUIIcons.Solid.NavHome: ImageVector
    get() = _navHome

private val _navHome: ImageVector by lazy {
    solidVector(
        name = "Solid.NavHome",
        path = "M2.4,11.2C2.4,9.55 2.98,8.75 4.22,7.7L10.1,2.78C11.2,1.85 12.8,1.85 13.9,2.78" +
            "L19.78,7.7C21.02,8.75 21.6,9.55 21.6,11.2V17.6C21.6,20.25 20.2,21.65 17.55,21.65" +
            "H15.2V16.65C15.2,14.88 13.77,13.45 12,13.45C10.23,13.45 8.8,14.88 8.8,16.65" +
            "V21.65H6.45C3.8,21.65 2.4,20.25 2.4,17.6Z",
    )
}

/** Bottom navigation Follow selected state (solid dual-person, paired with [io.github.suqi8.coui.kmp.icon.line.NavFollow]). */
val COUIIcons.Solid.NavFollow: ImageVector
    get() = _navFollow

private val _navFollow: ImageVector by lazy {
    solidVector(
        name = "Solid.NavFollow",
        path = circlePath(9.2f, 7.6f, 3.65f) +
            "M2.6,18.85C2.6,15.15 5.4,13.15 9.2,13.15C13.0,13.15 15.8,15.15 15.8,18.85" +
            "C15.8,20.35 14.85,21.3 13.2,21.3H5.2C3.55,21.3 2.6,20.35 2.6,18.85Z" +
            circlePath(16.9f, 8.75f, 2.75f) +
            "M15.9,13.4C19.1,13.65 21.4,15.35 21.4,18.35C21.4,19.7 20.5,20.6 19.0,20.6" +
            "H17.2C17.6,19.95 17.85,19.15 17.85,18.2C17.85,16.15 17.1,14.55 15.9,13.4Z",
    )
}

/** 底栏动态选中态（纯实心气泡 + EvenOdd 双条镂空，与 [io.github.suqi8.coui.kmp.icon.line.NavDynamic] 成对）。 */
val COUIIcons.Solid.NavDynamic: ImageVector
    get() = _navDynamic

private val _navDynamic: ImageVector by lazy {
    val barTop = roundedRectPath(6.4f, 7.7f, 11.2f, 2.0f, 1.0f)
    val barBottom = roundedRectPath(6.4f, 11.8f, 8.2f, 2.0f, 1.0f)
    solidVector(
        name = "Solid.NavDynamic",
        path = "M6.6,2.6H17.4C20.25,2.6 21.8,4.15 21.8,7V14.2C21.8,17.05 20.25,18.6 17.4,18.6" +
            "H10.2C9.05,18.6 8.45,18.78 7.52,19.45L4.55,21.55C3.35,22.38 2.2,21.75 2.2,20.32" +
            "V7C2.2,4.15 3.75,2.6 6.6,2.6Z" + barTop + barBottom,
        evenOdd = true,
    )
}

/** 底栏我的选中态（纯实心圆头与肩部，与 [io.github.suqi8.coui.kmp.icon.line.NavMe] 成对）。 */
val COUIIcons.Solid.NavMe: ImageVector
    get() = _navMe

private val _navMe: ImageVector by lazy {
    dualToneVector(
        name = "Solid.NavMe",
        layers = listOf(
            VectorLayer(path = circlePath(12f, 7.2f, 4.0f)),
            VectorLayer(
                path = "M3.5,18.75C3.5,15.1 7.05,13.1 12,13.1C16.95,13.1 20.5,15.1 20.5,18.75" +
                    "C20.5,20.45 19.35,21.6 17.3,21.6H6.7C4.65,21.6 3.5,20.45 3.5,18.75Z",
            ),
        ),
    )
}

/** 底栏信息流首页选中态（与 [io.github.suqi8.coui.kmp.icon.line.Feed] 同轮廓实心填充）。 */
val COUIIcons.Solid.Feed: ImageVector
    get() = _feed

private val _feed: ImageVector by lazy { solidVector("Solid.Feed", shape = NavFeedShape) }

/** 底栏消息选中态（与 [io.github.suqi8.coui.kmp.icon.line.Messages] 同轮廓实心填充）。 */
val COUIIcons.Solid.Messages: ImageVector
    get() = _messages

private val _messages: ImageVector by lazy { solidVector("Solid.Messages", shape = NavMessagesShape) }

/** 底栏个人主页选中态（与 [io.github.suqi8.coui.kmp.icon.line.Profile] 同轮廓实心填充）。 */
val COUIIcons.Solid.Profile: ImageVector
    get() = _profile

private val _profile: ImageVector by lazy { solidVector("Solid.Profile", shape = NavProfileShape) }

// ============================================================================
// Solid action & state icons
// ============================================================================

/** 实心红心（与 [io.github.suqi8.coui.kmp.icon.line.Heart] 成对）。 */
val COUIIcons.Solid.HeartFill: ImageVector
    get() = _heartFill

private val _heartFill: ImageVector by lazy {
    solidVector("Solid.HeartFill") {
        moveTo(12f, 20.4f)
        curveTo(10.2f, 18.8f, 3f, 14f, 3f, 9.2f)
        curveTo(3f, 6.3f, 5.3f, 4f, 8.1f, 4f)
        curveTo(9.7f, 4f, 11.1f, 4.8f, 12f, 6.2f)
        curveTo(12.9f, 4.8f, 14.3f, 4f, 15.9f, 4f)
        curveTo(18.7f, 4f, 21f, 6.3f, 21f, 9.2f)
        curveTo(21f, 14f, 13.8f, 18.8f, 12f, 20.4f)
        close()
    }
}

/** 实心锐角五角星（与 [io.github.suqi8.coui.kmp.icon.line.Star] 成对）。 */
val COUIIcons.Solid.StarFill: ImageVector
    get() = _starFill

private val _starFill: ImageVector by lazy {
    solidVector("Solid.StarFill") {
        moveTo(12f, 3.2f)
        lineTo(14.8f, 8.7f)
        lineTo(20.9f, 9.6f)
        lineTo(16.4f, 13.9f)
        lineTo(17.5f, 20f)
        lineTo(12f, 17.1f)
        lineTo(6.5f, 20f)
        lineTo(7.6f, 13.9f)
        lineTo(3.1f, 9.6f)
        lineTo(9.2f, 8.7f)
        close()
    }
}

/** 实心云朵（与 [io.github.suqi8.coui.kmp.icon.line.Cloud] 成对）。 */
val COUIIcons.Solid.CloudFill: ImageVector
    get() = _cloudFill

private val _cloudFill: ImageVector by lazy {
    solidVector("Solid.CloudFill") {
        moveTo(7.2f, 18.5f)
        horizontalLineTo(17.1f)
        curveTo(19.4f, 18.5f, 21.1f, 16.8f, 21.1f, 14.6f)
        curveTo(21.1f, 12.6f, 19.6f, 10.9f, 17.6f, 10.7f)
        curveTo(17.0f, 7.5f, 14.3f, 5.4f, 11.2f, 5.4f)
        curveTo(8.0f, 5.4f, 5.4f, 7.8f, 5.1f, 10.9f)
        curveTo(3.6f, 11.4f, 2.7f, 12.8f, 2.7f, 14.4f)
        curveTo(2.7f, 16.7f, 4.6f, 18.5f, 7.2f, 18.5f)
        close()
    }
}

/** 实心书签（与 [io.github.suqi8.coui.kmp.icon.line.Bookmark] 成对）。 */
val COUIIcons.Solid.BookmarkFill: ImageVector
    get() = _bookmarkFill

private val _bookmarkFill: ImageVector by lazy {
    solidVector("Solid.BookmarkFill") {
        moveTo(6.2f, 3.6f)
        horizontalLineTo(17.8f)
        curveTo(18.9f, 3.6f, 19.6f, 4.3f, 19.6f, 5.4f)
        verticalLineTo(20.1f)
        curveTo(19.6f, 20.6f, 19.0f, 20.9f, 18.6f, 20.6f)
        lineTo(12.0f, 16.7f)
        lineTo(5.4f, 20.6f)
        curveTo(5.0f, 20.9f, 4.4f, 20.6f, 4.4f, 20.1f)
        verticalLineTo(5.4f)
        curveTo(4.4f, 4.3f, 5.1f, 3.6f, 6.2f, 3.6f)
        close()
    }
}

/** Solid thumb-up icon with cuff wall at 8.6f (paired with [io.github.suqi8.coui.kmp.icon.line.ThumbUp]). */
val COUIIcons.Solid.ThumbUp: ImageVector
    get() = _thumbUp

private val _thumbUp: ImageVector by lazy {
    solidVector(
        name = "Solid.ThumbUp",
        path = "M5.5,9.7H8.6V19.9H5.5C4.65,19.9 4.0,19.25 4.0,18.4V11.2C4.0,10.35 4.65,9.7 5.5,9.7Z" +
            "M11.55,4.35C11.95,3.65 12.85,3.45 13.55,3.85C14.18,4.22 14.48,4.95 14.25,5.68" +
            "L13.4,9.15H18.0C19.45,9.15 20.45,10.35 20.15,11.78L18.9,17.95" +
            "C18.6,19.12 17.6,19.9 16.4,19.9H8.6V10.5Z",
    )
}

// ============================================================================
// Material & ColorOS special solid icons
// ============================================================================

/** Material 风格实心点赞（与 [io.github.suqi8.coui.kmp.icon.line.MaterialThumbUp] 成对）。 */
val COUIIcons.Solid.MaterialThumbUp: ImageVector
    get() = _materialThumbUp

private val _materialThumbUp: ImageVector by lazy {
    solidVector(
        name = "Solid.MaterialThumbUp",
        path = "M1,21h4V9H1v12zM23,10c0,-1.1 -0.9,-2 -2,-2h-6.31l0.95,-4.57 0.03,-0.32c0,-0.41 -0.17,-0.79 " +
            "-0.44,-1.06L14.17,1 7.59,7.59C7.22,7.95 7,8.45 7,9v10c0,1.1 0.9,2 2,2h9c0.83,0 1.54,-0.5 " +
            "1.84,-1.22l3.02,-7.05c0.09,-0.23 0.14,-0.47 0.14,-0.73v-2z",
    )
}

/** Material 风格实心键盘。 */
val COUIIcons.Solid.Keyboard: ImageVector
    get() = _keyboard

private val _keyboard: ImageVector by lazy {
    solidVector(
        name = "Solid.Keyboard",
        path = "M20,5L4,5c-1.1,0 -1.99,0.9 -1.99,2L2,17c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2L22,7c0,-1.1 " +
            "-0.9,-2 -2,-2zM11,8h2v2h-2L11,8zM11,11h2v2h-2v-2zM8,8h2v2L8,10L8,8zM8,11h2v2L8,13v-2zM7,13L5," +
            "13v-2h2v2zM7,10L5,10L5,8h2v2zM16,17L8,17v-2h8v2zM16,13h-2v-2h2v2zM16,10h-2L14,8h2v2zM19,13h-2v-2h2v2zM19," +
            "10h-2L17,8h2v2z",
    )
}

/** Material Symbols 实心首页（960 网格，与 [io.github.suqi8.coui.kmp.icon.line.MaterialHome] 成对）。 */
val COUIIcons.Solid.MaterialHome: ImageVector
    get() = _materialHome

private val _materialHome: ImageVector by lazy {
    symbolVector(
        name = "Solid.MaterialHome",
        path = "M160-200v-360q0-19 8.5-36t23.5-28l240-180q21-16 48-16t48 16l240 180q15 11 23.5 28t8.5 36v360q0 " +
            "33-23.5 56.5T720-120H600q-17 0-28.5-11.5T560-160v-200q0-17-11.5-28.5T520-400h-80q-17 0-28.5 " +
            "11.5T400-360v200q0 17-11.5 28.5T360-120H240q-33 0-56.5-23.5T160-200Z",
    )
}

/** Material Symbols 实心人物（960 网格，与 [io.github.suqi8.coui.kmp.icon.line.MaterialPerson] 成对）。 */
val COUIIcons.Solid.MaterialPerson: ImageVector
    get() = _materialPerson

private val _materialPerson: ImageVector by lazy {
    symbolVector(
        name = "Solid.MaterialPerson",
        path = "M480-480q-66 0-113-47t-47-113q0-66 47-113t113-47q66 0 113 47t47 113q0 66-47 113t-113 47ZM160-240v-32q0-34 " +
            "17.5-62.5T224-378q62-31 126-46.5T480-440q66 0 130 15.5T736-378q29 15 46.5 43.5T800-272v32q0 33-23.5 " +
            "56.5T720-160H240q-33 0-56.5-23.5T160-240Z",
    )
}

/** Material 风格实心五角星（用于评分徽章等）。 */
val COUIIcons.Solid.MaterialStar: ImageVector
    get() = _materialStar

private val _materialStar: ImageVector by lazy {
    solidVector(
        name = "Solid.MaterialStar",
        path = "M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z",
    )
}

/** ColorOS 实况图徽标：点环套同心圆（19x18 原始比例，0.95f 不透明度与 EvenOdd 填充）。 */
val COUIIcons.Solid.LivePhoto: ImageVector
    get() = _livePhoto

private val _livePhoto: ImageVector by lazy {
    solidVector(
        name = "Solid.LivePhoto",
        defaultWidth = 19.dp,
        defaultHeight = 18.dp,
        viewportWidth = 19f,
        viewportHeight = 18f,
        fillAlpha = 0.95f,
        evenOdd = true,
        path = "M9.382,1.89C9.684,1.89 9.928,1.646 9.928,1.345C9.928,1.044 9.684,0.8 9.382,0.8C9.081,0.8 8.837,1.044 8.837,1.345C8.837,1.646 9.081,1.89 9.382,1.89Z" +
            "M11.226,2.133C11.517,2.211 11.816,2.039 11.894,1.748C11.972,1.457 11.799,1.158 11.508,1.08C11.217,1.002 10.918,1.175 10.84,1.465C10.762,1.756 10.935,2.055 11.226,2.133Z" +
            "M13.681,2.643C13.53,2.903 13.196,2.993 12.936,2.842C12.675,2.692 12.585,2.358 12.736,2.097C12.887,1.837 13.22,1.747 13.481,1.898C13.742,2.048 13.831,2.382 13.681,2.643Z" +
            "M15.54,5.445C15.691,5.706 16.024,5.795 16.285,5.644C16.546,5.494 16.635,5.16 16.485,4.9C16.334,4.639 16,4.549 15.74,4.7C15.479,4.851 15.389,5.184 15.54,5.445Z" +
            "M15.181,3.972C14.968,4.185 14.622,4.185 14.409,3.972C14.196,3.759 14.196,3.414 14.409,3.201C14.622,2.988 14.968,2.988 15.181,3.201C15.394,3.414 15.394,3.759 15.181,3.972Z" +
            "M16.253,7.16C16.331,7.451 16.63,7.623 16.921,7.545C17.212,7.467 17.384,7.168 17.306,6.877C17.229,6.586 16.93,6.414 16.639,6.492C16.348,6.57 16.175,6.869 16.253,7.16Z" +
            "M17.038,9.545C16.737,9.545 16.493,9.301 16.493,9C16.493,8.698 16.737,8.454 17.038,8.454C17.34,8.454 17.584,8.698 17.584,9C17.584,9.301 17.34,9.545 17.038,9.545Z" +
            "M16.253,10.84C16.175,11.131 16.348,11.43 16.639,11.508C16.93,11.586 17.229,11.413 17.307,11.122C17.385,10.832 17.212,10.533 16.921,10.455C16.63,10.377 16.331,10.549 16.253,10.84Z" +
            "M15.737,13.299C15.476,13.149 15.387,12.815 15.537,12.554C15.688,12.293 16.021,12.204 16.282,12.355C16.543,12.505 16.632,12.839 16.482,13.1C16.331,13.36 15.998,13.45 15.737,13.299Z" +
            "M14.411,14.027C14.198,14.24 14.198,14.585 14.411,14.798C14.624,15.011 14.969,15.011 15.182,14.798C15.395,14.585 15.395,14.24 15.182,14.027C14.969,13.814 14.624,13.814 14.411,14.027Z" +
            "M12.741,15.901C12.591,15.64 12.68,15.307 12.941,15.156C13.202,15.006 13.535,15.095 13.686,15.356C13.836,15.617 13.747,15.95 13.486,16.101C13.225,16.251 12.892,16.162 12.741,15.901Z" +
            "M11.224,15.867C10.933,15.945 10.76,16.244 10.838,16.535C10.916,16.826 11.215,16.998 11.506,16.92C11.797,16.842 11.97,16.543 11.892,16.252C11.814,15.962 11.515,15.789 11.224,15.867Z" +
            "M8.839,16.654C8.839,16.353 9.084,16.109 9.385,16.109C9.686,16.109 9.93,16.353 9.93,16.654C9.93,16.956 9.686,17.2 9.385,17.2C9.084,17.2 8.839,16.956 8.839,16.654Z" +
            "M7.541,15.866C7.25,15.788 6.951,15.961 6.873,16.252C6.796,16.543 6.968,16.842 7.259,16.92C7.55,16.998 7.849,16.825 7.927,16.534C8.005,16.243 7.832,15.944 7.541,15.866Z" +
            "M5.087,15.357C5.237,15.096 5.571,15.007 5.831,15.157C6.092,15.308 6.182,15.642 6.031,15.902C5.88,16.163 5.547,16.253 5.286,16.102C5.025,15.951 4.936,15.618 5.087,15.357Z" +
            "M4.358,14.027C4.145,13.814 3.8,13.814 3.587,14.027C3.374,14.24 3.374,14.586 3.587,14.799C3.8,15.012 4.145,15.012 4.358,14.799C4.571,14.586 4.571,14.24 4.358,14.027Z" +
            "M2.482,12.355C2.743,12.205 3.077,12.294 3.227,12.555C3.378,12.816 3.288,13.149 3.028,13.3C2.767,13.45 2.433,13.361 2.283,13.1C2.132,12.839 2.221,12.506 2.482,12.355Z" +
            "M2.514,10.84C2.436,10.549 2.137,10.377 1.846,10.454C1.555,10.532 1.383,10.831 1.461,11.122C1.539,11.413 1.838,11.586 2.129,11.508C2.42,11.43 2.592,11.131 2.514,10.84Z" +
            "M1.729,8.455C2.03,8.455 2.274,8.699 2.274,9C2.274,9.301 2.03,9.545 1.729,9.545C1.428,9.545 1.184,9.301 1.184,9C1.184,8.699 1.428,8.455 1.729,8.455Z" +
            "M2.514,7.159C2.592,6.869 2.419,6.57 2.128,6.492C1.837,6.414 1.538,6.586 1.46,6.877C1.382,7.168 1.555,7.467 1.846,7.545C2.137,7.623 2.436,7.45 2.514,7.159Z" +
            "M3.03,4.7C3.291,4.851 3.38,5.185 3.23,5.445C3.079,5.706 2.746,5.795 2.485,5.645C2.224,5.494 2.135,5.161 2.285,4.9C2.436,4.639 2.769,4.55 3.03,4.7Z" +
            "M4.356,3.973C4.569,3.76 4.569,3.415 4.356,3.202C4.143,2.989 3.798,2.989 3.585,3.202C3.372,3.415 3.372,3.76 3.585,3.973C3.798,4.186 4.143,4.186 4.356,3.973Z" +
            "M6.026,2.098C6.176,2.359 6.087,2.693 5.826,2.843C5.566,2.994 5.232,2.905 5.081,2.644C4.931,2.383 5.02,2.049 5.281,1.899C5.542,1.748 5.875,1.838 6.026,2.098Z" +
            "M7.543,2.133C7.834,2.055 8.007,1.756 7.929,1.465C7.851,1.174 7.552,1.001 7.261,1.079C6.97,1.157 6.798,1.456 6.876,1.747C6.953,2.038 7.253,2.211 7.543,2.133Z" +
            "M9.384,13.378C11.803,13.378 13.763,11.418 13.763,9C13.763,6.581 11.803,4.621 9.384,4.621C6.966,4.621 5.006,6.581 5.006,9C5.006,11.418 6.966,13.378 9.384,13.378Z" +
            "M9.384,14.74C12.554,14.74 15.124,12.17 15.124,9C15.124,5.83 12.554,3.26 9.384,3.26C6.214,3.26 3.644,5.83 3.644,9C3.644,12.17 6.214,14.74 9.384,14.74Z" +
            "M9.383,11.46C10.741,11.46 11.843,10.359 11.843,9C11.843,7.641 10.741,6.54 9.383,6.54C8.024,6.54 6.923,7.641 6.923,9C6.923,10.359 8.024,11.46 9.383,11.46Z",
    )
}

/** 通知气泡：单色实心对话气泡。 */
val COUIIcons.Solid.NotificationBubble: ImageVector
    get() = _notificationBubble

private val _notificationBubble: ImageVector by lazy {
    solidVector(
        name = "Solid.NotificationBubble",
        path = "M20,2H4c-1.1,0 -2,0.9 -2,2v18l4,-4h14c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2z",
    )
}

/** 弯曲回复箭头（用于评论回复标签）。 */
val COUIIcons.Solid.ReplyCurve: ImageVector
    get() = _replyCurve

private val _replyCurve: ImageVector by lazy {
    solidVector(
        name = "Solid.ReplyCurve",
        path = "M10,9V5l-7,7 7,7v-4.1c5,0 8.5,1.6 11,5.1 -1,-5 -4,-10 -11,-11z",
    )
}

/** 跳过片段（Material skip_next 实心三角与竖条）。 */
val COUIIcons.Solid.SkipSegment: ImageVector
    get() = _skipSegment

private val _skipSegment: ImageVector by lazy {
    solidVector(
        name = "Solid.SkipSegment",
        path = "M6,18l8.5,-6L6,6v12zM16,6v12h2V6h-2z",
    )
}

/** 亮度调节太阳（Material brightness）。 */
val COUIIcons.Solid.Brightness: ImageVector
    get() = _brightness

private val _brightness: ImageVector by lazy {
    solidVector(
        name = "Solid.Brightness",
        path = "M20,15.31L23.31,12L20,8.69V4h-4.69L12,0.69L8.69,4H4v4.69L0.69,12L4,15.31V20h4.69L12,23.31" +
            "L15.31,20H20V15.31zM12,17.5c-3.04,0 -5.5,-2.46 -5.5,-5.5s2.46,-5.5 5.5,-5.5 5.5,2.46 5.5,5.5 " +
            "-2.46,5.5 -5.5,5.5zM12,8.5c-1.93,0 -3.5,1.57 -3.5,3.5s1.57,3.5 3.5,3.5 3.5,-1.57 3.5,-3.5 " +
            "-1.57,-3.5 -3.5,-3.5z",
    )
}

/** 音量调节喇叭（Material volume_up）。 */
val COUIIcons.Solid.Volume: ImageVector
    get() = _volume

private val _volume: ImageVector by lazy {
    solidVector(
        name = "Solid.Volume",
        path = "M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77 -1.02,-3.29 -2.5,-4.03v8.05c1.48,-0.73 2.5,-2.25 " +
            "2.5,-4.02zM14,3.23v2.06c2.89,0.86 5,3.54 5,6.71s-2.11,5.85 -5,6.71v2.06c4.01,-0.91 7,-4.49 " +
            "7,-8.77s-2.99,-7.86 -7,-8.77z",
    )
}
