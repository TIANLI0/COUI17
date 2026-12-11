// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0
package io.github.suqi8.coui.kmp.kit.layout

// Ported from COUI-Kit (ItosEO/COUI-Kit) coui/src/main/java/com/itos/coui/layout/CouiImeInsets.kt.

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContextWrapper
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import java.util.WeakHashMap

@Composable
internal actual fun ConfigureCouiImeWindow() {
    val view = LocalView.current
    val window = remember(view) {
        // Dialog or nested ComposeView inherits the softInputMode managed by DialogProperties.
        if (generateSequence(view) { it.parent as? View }.any { it is DialogWindowProvider }) {
            return@remember null
        }
        var context = view.context
        while (context is ContextWrapper && context !is Activity) {
            context = context.baseContext
        }
        (context as? Activity)?.window
    } ?: return

    DisposableEffect(window) {
        val decorView = window.decorView
        val adjustment = imeWindowAdjustments.getOrPut(window) {
            val original = ImeWindowAdjustment(
                originalAdjustment = window.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST,
                originalScrollContainer = decorView.isScrollContainer,
            )
            // Ensure ViewRootImpl uses resize instead of pan when hosting IME-padded bottom bars.
            decorView.isScrollContainer = true
            @Suppress("DEPRECATION")
            window.setImeAdjustment(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            original
        }
        adjustment.users++
        onDispose {
            adjustment.users--
            if (adjustment.users == 0) {
                decorView.isScrollContainer = adjustment.originalScrollContainer
                window.setImeAdjustment(adjustment.originalAdjustment)
                imeWindowAdjustments.remove(window)
            }
        }
    }
}

private val imeWindowAdjustments = WeakHashMap<Window, ImeWindowAdjustment>()

@SuppressLint("WrongConstant")
private fun Window.setImeAdjustment(adjustment: Int) {
    val params = attributes
    params.softInputMode = (params.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST.inv()) or adjustment
    attributes = params
}

private class ImeWindowAdjustment(
    val originalAdjustment: Int,
    val originalScrollContainer: Boolean,
) {
    var users = 0
}
