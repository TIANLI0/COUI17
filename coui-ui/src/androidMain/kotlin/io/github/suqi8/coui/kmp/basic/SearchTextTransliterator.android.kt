// Copyright 2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0
package io.github.suqi8.coui.kmp.basic

import android.icu.text.Transliterator
import android.os.Build
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

internal actual object PlatformSearchTransliterator {
    private val warmUpStarted = AtomicBoolean(false)

    @Volatile
    private var t2sInstance: Any? = null

    @Volatile
    private var hanLatinInstance: Any? = null

    @Volatile
    private var icuReady: Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q

    private val charCache = ConcurrentHashMap<Char, String>()

    actual fun isIcuReady(): Boolean = icuReady

    actual fun warmUpAsync() {
        if (icuReady || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        if (!warmUpStarted.compareAndSet(false, true)) return
        Thread(
            {
                t2sInstance = runCatching { Transliterator.getInstance("Traditional-Simplified") }.getOrNull()
                hanLatinInstance = runCatching { Transliterator.getInstance("Han-Latin") }.getOrNull()
                icuReady = true
            },
            "coui-search-icu-warmup",
        ).apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY - 1
        }.start()
    }

    actual fun normalizeBasic(input: String): String {
        if (input.isEmpty()) return input
        var needsNfkc = false
        var hasUpperAscii = false
        for (i in input.indices) {
            val ch = input[i]
            val code = ch.code
            if (code < 128) {
                if (code in 'A'.code..'Z'.code) hasUpperAscii = true
            } else if (ch !in '\u4E00'..'\u9FFF') {
                needsNfkc = true
                break
            }
        }
        if (!needsNfkc) {
            if (!hasUpperAscii) return input
            val chars = CharArray(input.length)
            for (i in input.indices) {
                val ch = input[i]
                chars[i] = if (ch in 'A'..'Z') (ch.code + 32).toChar() else ch
            }
            return String(chars)
        }
        val nfkc = Normalizer.normalize(input, Normalizer.Form.NFKC)
        return nfkc.lowercase(Locale.ROOT)
    }

    actual fun toSimplified(text: String): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !hasCjkOrExt(text)) return text
        val tr = t2sInstance as? Transliterator
        if (tr == null) {
            warmUpAsync()
            return text
        }
        return runCatching { tr.transliterate(text) }.getOrDefault(text)
    }

    actual fun hanToPinyin(ch: Char): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return ""
        charCache[ch]?.let { return it }
        val tr = hanLatinInstance as? Transliterator
        if (tr == null) {
            warmUpAsync()
            return ""
        }
        val raw = runCatching { tr.transliterate(ch.toString()) }.getOrDefault("")
        val stripped = stripToneMarksKeepUmlaut(raw)
        charCache.putIfAbsent(ch, stripped)
        return stripped
    }

    private fun hasCjkOrExt(text: String): Boolean {
        for (i in text.indices) {
            if (text[i] >= '\u2E80') return true
        }
        return false
    }

    private fun stripToneMarksKeepUmlaut(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (i in raw.indices) {
            when (val c = raw[i].lowercaseChar()) {
                in 'a'..'z' -> sb.append(c)

                'ā', 'á', 'ǎ', 'à' -> sb.append('a')

                'ē', 'é', 'ě', 'è' -> sb.append('e')

                'ī', 'í', 'ǐ', 'ì' -> sb.append('i')

                'ō', 'ó', 'ǒ', 'ò' -> sb.append('o')

                'ū', 'ú', 'ǔ', 'ù' -> sb.append('u')

                'ǖ', 'ǘ', 'ǚ', 'ǜ', 'ü' -> sb.append('ü')

                'ń', 'ň', 'ǹ' -> sb.append('n')

                'ḿ' -> sb.append('m')

                else -> {
                    if (c.code >= 128) {
                        val decomposed = Normalizer.normalize(c.toString(), Normalizer.Form.NFD)
                        for (dc in decomposed) {
                            if (dc in 'a'..'z') sb.append(dc)
                        }
                    }
                }
            }
        }
        return sb.toString()
    }
}

internal actual fun <K : Any, V : Any> createSearchCache(): MutableMap<K, V> = ConcurrentHashMap()
