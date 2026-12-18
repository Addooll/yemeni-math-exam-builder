package com.example.math

object MathFormatter {
    private val easternDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toEasternDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(easternDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toWesternDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = easternDigits.indexOf(ch)
            if (idx >= 0) {
                sb.append(('0'.code + idx).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDigits(input: String, useEastern: Boolean): String {
        return if (useEastern) toEasternDigits(input) else toWesternDigits(input)
    }

    fun formatNumber(number: Int, useEastern: Boolean): String {
        return formatDigits(number.toString(), useEastern)
    }

    sealed interface MathSegment {
        data class PlainText(val text: String) : MathSegment
        data class Fraction(val numerator: String, val denominator: String) : MathSegment
        data class Radical(val index: String?, val radicand: String) : MathSegment
        data class Superscript(val base: String, val power: String) : MathSegment
    }

    private val tokenRegex = Regex(
        """\{([^{}/]+?)/([^{}/]+?)\}|(∛|√)\(([^()]+)\)|([أ-يA-Za-z0-9٠-٩\)]+)\^([0-9٠-٩أ-يA-Za-z+\-]+)"""
    )

    fun parseSegments(raw: String, useEastern: Boolean): List<MathSegment> {
        val normalized = formatDigits(raw, useEastern)
        val result = mutableListOf<MathSegment>()
        var cursor = 0
        for (match in tokenRegex.findAll(normalized)) {
            if (match.range.first > cursor) {
                result.add(MathSegment.PlainText(normalized.substring(cursor, match.range.first)))
            }
            when {
                match.groupValues[1].isNotEmpty() -> {
                    result.add(
                        MathSegment.Fraction(
                            numerator = match.groupValues[1].trim(),
                            denominator = match.groupValues[2].trim()
                        )
                    )
                }
                match.groupValues[3].isNotEmpty() -> {
                    val index = if (match.groupValues[3] == "∛") {
                        if (useEastern) "٣" else "3"
                    } else null
                    result.add(
                        MathSegment.Radical(
                            index = index,
                            radicand = match.groupValues[4]
                        )
                    )
                }
                match.groupValues[5].isNotEmpty() -> {
                    result.add(
                        MathSegment.Superscript(
                            base = match.groupValues[5],
                            power = match.groupValues[6]
                        )
                    )
                }
            }
            cursor = match.range.last + 1
        }
        if (cursor < normalized.length) {
            result.add(MathSegment.PlainText(normalized.substring(cursor)))
        }
        if (result.isEmpty()) {
            result.add(MathSegment.PlainText(normalized))
        }
        return result
    }

    fun toPlainPrintableText(raw: String, useEastern: Boolean): String {
        val segments = parseSegments(raw, useEastern)
        val sb = StringBuilder()
        for (seg in segments) {
            when (seg) {
                is MathSegment.PlainText -> sb.append(seg.text)
                is MathSegment.Fraction -> sb.append("(${seg.numerator} / ${seg.denominator})")
                is MathSegment.Radical -> {
                    val prefix = if (seg.index != null) "∛" else "√"
                    sb.append("$prefix(${seg.radicand})")
                }
                is MathSegment.Superscript -> sb.append("${seg.base}^${seg.power}")
            }
        }
        return sb.toString()
    }
}
