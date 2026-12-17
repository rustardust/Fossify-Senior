package org.fossify.math.helpers

import android.content.Context
import android.media.MediaPlayer
import org.fossify.math.R
import java.util.ArrayDeque

object ChineseSpeech {
    private val DIGIT_IDS = intArrayOf(
        R.raw.zero, R.raw.one, R.raw.two, R.raw.three, R.raw.four,
        R.raw.five, R.raw.six, R.raw.seven, R.raw.eight, R.raw.nine
    )
    private val TEN = R.raw.ten
    private val HUNDRED = R.raw.hundred
    private val THOUSAND = R.raw.thousand
    private val TEN_THOUSAND = R.raw.tenthousand
    private val HUNDRED_MILLION = R.raw.hundredmillion
    private val POINT = R.raw.point
    private val NEGATIVE = R.raw.fuhao

    fun symbolTokens(symbol: String): List<Int> = when (symbol) {
        "plus", "+" -> listOf(R.raw.plus)
        "minus", "-" -> listOf(R.raw.minus)
        "multiply", "×", "*" -> listOf(R.raw.multiply)
        "divide", "÷", "/" -> listOf(R.raw.divide)
        "equals", "=" -> listOf(R.raw.equal)
        "percent", "%" -> listOf(R.raw.percent)
        "power", "^" -> listOf(R.raw.pow)
        "root", "√" -> listOf(R.raw.radical)
        "clear", "reset", "C", "AC" -> listOf(R.raw.ac)
        "decimal", "." -> listOf(POINT)
        else -> symbol.mapNotNull { ch ->
            when {
                ch.isDigit() -> DIGIT_IDS[ch - '0']
                ch == '.' -> POINT
                ch == '-' || ch == '−' -> NEGATIVE
                else -> null
            }
        }
    }

    fun keyToken(id: Int): Int? = when (id) {
        R.id.btn_0 -> DIGIT_IDS[0]
        R.id.btn_1 -> DIGIT_IDS[1]
        R.id.btn_2 -> DIGIT_IDS[2]
        R.id.btn_3 -> DIGIT_IDS[3]
        R.id.btn_4 -> DIGIT_IDS[4]
        R.id.btn_5 -> DIGIT_IDS[5]
        R.id.btn_6 -> DIGIT_IDS[6]
        R.id.btn_7 -> DIGIT_IDS[7]
        R.id.btn_8 -> DIGIT_IDS[8]
        R.id.btn_9 -> DIGIT_IDS[9]
        R.id.btn_decimal -> POINT
        else -> null
    }

    fun negativeTokens(): List<Int> = listOf(NEGATIVE)

    fun valueToTokens(rawValue: String): List<Int> {
        var value = rawValue.trim()
        if (value.isEmpty()) return emptyList()
        if (value.contains("NaN", ignoreCase = true) || value.contains("∞") || value.contains("Error", ignoreCase = true)) {
            return emptyList()
        }

        val decimalSeparator = getDecimalSeparator()
        val groupingSeparator = getGroupingSeparator()
        if (groupingSeparator != decimalSeparator) {
            value = value.replace(groupingSeparator, "")
        }
        if (decimalSeparator != ".") {
            value = value.replace(decimalSeparator, ".")
        }
        value = value.replace("−", "-").replace(" ", "")

        // Scientific notation, e.g. 1.23E-10
        val expIndex = value.indexOfFirst { it == 'E' || it == 'e' }
        if (expIndex > 0) {
            val mantissa = value.substring(0, expIndex)
            val exponent = value.substring(expIndex + 1)
            val tokens = mutableListOf<Int>()
            tokens.addAll(valueToTokens(mantissa))
            tokens.add(R.raw.ede)
            var expPart = exponent
            if (expPart.startsWith("-") || expPart.startsWith("−")) {
                tokens.add(NEGATIVE)
                expPart = expPart.substring(1)
            } else if (expPart.startsWith("+")) {
                expPart = expPart.substring(1)
            }
            expPart.forEach { ch -> if (ch.isDigit()) tokens.add(DIGIT_IDS[ch - '0']) }
            return tokens
        }

        val negative = value.startsWith("-")
        if (negative) value = value.substring(1)
        if (value.startsWith("+")) value = value.substring(1)
        if (value.isEmpty()) return emptyList()

        val digitPattern = Regex("^\\d*(\\.\\d*)?$")
        if (!digitPattern.matches(value) || value == ".") {
            // Not a plain number - read whatever digits/point are present.
            return value.mapNotNull { ch ->
                when {
                    ch.isDigit() -> DIGIT_IDS[ch - '0']
                    ch == '.' -> POINT
                    else -> null
                }
            }.let { if (negative) listOf(NEGATIVE) + it else it }
        }

        val integerRaw = value.substringBefore('.')
        val fractionPart = value.substringAfter('.', "")
        val integerPart = integerRaw.trimStart('0').ifEmpty { "0" }

        val tokens = mutableListOf<Int>()
        if (negative) tokens.add(NEGATIVE)
        tokens.addAll(integerToTokens(integerPart))
        if (fractionPart.isNotEmpty()) {
            tokens.add(POINT)
            fractionPart.forEach { ch ->
                if (ch.isDigit()) tokens.add(DIGIT_IDS[ch - '0'])
            }
        }
        return tokens
    }

    private fun integerToTokens(digits: String): List<Int> {
        if (digits == "0") return listOf(DIGIT_IDS[0])
        val groups = mutableListOf<Int>()
        var end = digits.length
        while (end > 0) {
            val start = maxOf(0, end - 4)
            groups.add(digits.substring(start, end).toInt())
            end = start
        }

        val tokens = mutableListOf<Int>()
        var zeroPending = false
        var started = false
        for (groupIndex in groups.indices.reversed()) {
            val group = groups[groupIndex]
            if (group == 0) {
                if (started) zeroPending = true
                continue
            }
            if (started && (zeroPending || group < 1000)) {
                // Collapse multiple skipped groups/zeros into a single 零.
                if (tokens.lastOrNull() != DIGIT_IDS[0]) {
                    tokens.add(DIGIT_IDS[0])
                }
            }
            zeroPending = false
            tokens.addAll(groupToTokens(group, omitLeadingOne = group in 2..19))
            tokens.addAll(groupUnitTokens(groupIndex))
            started = true
        }
        return tokens
    }

    private fun groupToTokens(group: Int, omitLeadingOne: Boolean): List<Int> {
        val units = intArrayOf(THOUSAND, HUNDRED, TEN, 0)
        val digits = intArrayOf(group / 1000, (group / 100) % 10, (group / 10) % 10, group % 10)
        val result = mutableListOf<Int>()
        var started = false
        var pendingZero = false
        for (i in 0..3) {
            val digit = digits[i]
            if (digit == 0) {
                if (started && digits.drop(i + 1).any { it != 0 }) {
                    pendingZero = true
                }
            } else {
                if (pendingZero) {
                    if (result.lastOrNull() != DIGIT_IDS[0]) {
                        result.add(DIGIT_IDS[0])
                    }
                    pendingZero = false
                }
                val omitOne = i == 2 && digit == 1 && !started && omitLeadingOne
                if (!omitOne) {
                    result.add(DIGIT_IDS[digit])
                }
                if (i < 3) {
                    result.add(units[i])
                }
                started = true
            }
        }
        return result
    }

    private fun groupUnitTokens(groupIndex: Int): List<Int> {
        if (groupIndex <= 0) return emptyList()
        val result = mutableListOf<Int>()
        if (groupIndex % 2 == 1) {
            result.add(TEN_THOUSAND)
        }
        repeat(groupIndex / 2) {
            result.add(HUNDRED_MILLION)
        }
        return result
    }
}

class VoiceSpeaker(context: Context) {
    private val appContext = context.applicationContext
    private val queue = ArrayDeque<Int>()
    private var player: MediaPlayer? = null

    fun speak(vararg resIds: Int) {
        speak(resIds.toList())
    }

    fun speak(resIds: List<Int>) {
        if (resIds.isEmpty()) return
        queue.addAll(resIds)
        if (player == null) {
            playNext()
        }
    }

    private fun playNext() {
        val resId = queue.poll()
        if (resId == null || resId == 0) return
        val mediaPlayer = MediaPlayer.create(appContext, resId) ?: return
        player = mediaPlayer
        mediaPlayer.setOnCompletionListener {
            it.release()
            if (player === it) {
                player = null
            }
            playNext()
        }
        mediaPlayer.setOnErrorListener { mp, _, _ ->
            mp.release()
            if (player === mp) {
                player = null
            }
            playNext()
            true
        }
        try {
            mediaPlayer.start()
        } catch (_: Exception) {
            mediaPlayer.release()
            if (player === mediaPlayer) {
                player = null
            }
            playNext()
        }
    }

    fun stop() {
        queue.clear()
        player?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
            it.release()
        }
        player = null
    }
}
