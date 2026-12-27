package net.funbari.common.utils

import net.funbari.common.constant.CommonErrors
import net.funbari.common.exceptions.BusinessException
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

/**
 * ある型から別の型へと変換する汎用ユーティリティクラス
 */
open class FormatUtils {
    companion object {
        private val logger: Logger = LogManager.getLogger(FormatUtils::class.java)

        @JvmField
        val NULL_PATTERN: Pattern = Pattern.compile("^‐+$|^-+$|^$")

        @JvmField
        val NUMBER_PATTERN: Pattern = Pattern.compile("\\d+")

        @JvmStatic
        fun escapeHTML(inStr: String?): String? {
            if (inStr == null) {
                return null
            }
            var str = inStr
            str = str.replace("<", "＜")
            str = str.replace(">", "＞")
            return str
        }

        @JvmStatic
        fun check(obj: Any?, inName: String?) {
            if (obj == null) {
                throw BusinessException(CommonErrors.OBJECT_NOT_FOUND, inName)
            }
        }

        @JvmStatic
        fun def(value: Int?, defaultVal: Int): Int {
            return value ?: defaultVal
        }

        @JvmStatic
        fun isWeekday(inDate: LocalDate): Boolean {
            return inDate.dayOfWeek != DayOfWeek.SATURDAY &&
                inDate.dayOfWeek != DayOfWeek.SUNDAY
        }

        @JvmStatic
        fun parseDateMonthDay(inDateText: String, inDateFormat: String): LocalDate {
            val dateFormat = DateTimeFormatter.ofPattern("yyyy/$inDateFormat")
            val year = LocalDate.now().year
            val date = LocalDate.parse("$year/$inDateText", dateFormat)
            if (LocalDate.now() < date) {
                return date.plusYears(-1)
            }
            return date
        }

        /**
         * 全角文字を半角文字にするメソッド
         */
        @JvmStatic
        fun toHalfCharacter(inText: String?): String? {
            if (inText == null) {
                return null
            }
            val sb = StringBuilder()
            for (i in inText.indices) {
                var c = inText[i]
                if (c in 'ａ'..'ｚ') {
                    c = (c - 'ａ' + 'a'.code).toChar()
                } else if (c in 'Ａ'..'Ｚ') {
                    c = (c - 'Ａ' + 'A'.code).toChar()
                }
                sb.append(c)
            }
            return sb.toString()
        }

        /**
         * 浮動小数点をパーセント表記にするメソッド
         */
        @JvmStatic
        fun toPercentText(inValue: Float?): String? {
            if (inValue == null) {
                return null
            }
            val value = inValue * 100.0f
            return String.format("%.1f", value) + '%'
        }

        @JvmStatic
        fun toArrayObject(inValues: Collection<Any?>): Array<Any?> {
            return inValues.toTypedArray()
        }

        @JvmStatic
        fun toArray(inValues: Collection<String>): Array<String> {
            return inValues.toTypedArray()
        }

        @JvmStatic
        fun toList(inValues: Array<String>): MutableList<String> {
            return ArrayList(inValues.asList())
        }

        @JvmStatic
        fun parseLong(inText: String?): Long? {
            if (isNull(inText)) {
                return null
            }
            return try {
                inText!!.toLong()
            } catch (e: Exception) {
                logger.warn("", e)
                null
            }
        }

        @JvmStatic
        fun dirty2Long(inText: String?): Long? {
            return try {
                val parser = DirtyParser(inText)
                parser.toLong()
            } catch (ex: Exception) {
                null
            }
        }

        @JvmStatic
        fun dirty2Int(inText: String?): Int? {
            return try {
                val parser = DirtyParser(inText)
                parser.toInteger()
            } catch (ex: Exception) {
                null
            }
        }

        @JvmStatic
        fun dirty2Float(inText: String?): Float? {
            val parser = DirtyParser(inText)
            return try {
                val floatResult = parser.toFloat()
                if (floatResult != null) {
                    return floatResult
                }
                val longResult = parser.toLong()
                longResult?.toFloat()
            } catch (ex: Exception) {
                null
            }
        }

        @JvmStatic
        fun dirty2Double(inText: String?): Double? {
            val parser = DirtyParser(inText)
            val doubleResult = parser.toDouble()
            if (doubleResult != null) {
                return doubleResult
            }
            val longResult = parser.toLong()
            return longResult?.toDouble()
        }

        @JvmStatic
        fun toRatio(inPercentText: String?): Float? {
            if (isNull(inPercentText)) {
                return null
            }
            val text = inPercentText!!.replace("%", "")
            val parseValue = parseFloat(text) ?: return null
            return 0.01f * parseValue
        }

        @JvmStatic
        fun parseDouble(inValue: String?): Double? {
            if (isNull(inValue)) {
                return null
            }
            return try {
                inValue!!.toDouble()
            } catch (e: Exception) {
                logger.warn("", e)
                null
            }
        }

        @JvmStatic
        fun parseFloat(inValue: String?): Float? {
            if (isNull(inValue)) {
                return null
            }
            return try {
                inValue!!.toFloat()
            } catch (e: Exception) {
                logger.warn("", e)
                null
            }
        }

        @JvmStatic
        fun isNull(inValue: String?): Boolean {
            if (inValue == null) {
                return true
            }
            val value = inValue.replace(" ", "")
            return NULL_PATTERN.matcher(value).find()
        }

        @JvmStatic
        fun parseInt(inValue: String?): Int? {
            if (isNull(inValue)) {
                return null
            }
            return try {
                inValue!!.toInt()
            } catch (e: Exception) {
                logger.warn("", e)
                null
            }
        }

        @JvmStatic
        fun parseBoolean(inValue: String?): Boolean? {
            if (isNull(inValue)) {
                return null
            }
            return try {
                inValue!!.toBoolean()
            } catch (e: Exception) {
                logger.warn("", e)
                null
            }
        }

        @JvmStatic
        fun format(inBase: String?, vararg args: String?): String? {
            if (inBase == null) {
                return null
            }
            if (args.isEmpty()) {
                return inBase
            }
            var result: String = inBase
            for (i in args.indices) {
                val idx = "{$i}"
                val value = args[i] ?: ""
                result = result.replace(idx, value)
            }
            return result
        }
    }
}

internal class DirtyParser(private var mBaseText: String?) {
    private var result: Long = 1

    fun cleanDirty() {
        var text = mBaseText ?: return
        text = text.replace(",", "")

        if (text.contains("兆")) {
            result *= 1000000000000L
            text = text.replace("兆", "")
        }

        if (text.contains("百万")) {
            result *= 1000000
            text = text.replace("百万", "")
        }

        if (text.contains("万")) {
            result *= 10000
            text = text.replace("万", "")
        }

        if (text.contains("千")) {
            result *= 1000
            text = text.replace("千", "")
        }

        if (text.contains("億")) {
            result *= 100000000
            text = text.replace("億", "")
        }
        mBaseText = text
    }

    fun toDouble(): Double? {
        if (FormatUtils.isNull(mBaseText)) {
            return null
        }
        cleanDirty()
        val match = FLOAT_REGEX.matcher(mBaseText!!)
        if (!match.find()) {
            return null
        }
        val parseValue = FormatUtils.parseDouble(match.group(1))
        return if (parseValue == null) null else result * parseValue
    }

    fun toFloat(): Float? {
        if (FormatUtils.isNull(mBaseText)) {
            return null
        }
        cleanDirty()
        val match = FLOAT_REGEX.matcher(mBaseText!!)
        if (!match.find()) {
            return null
        }
        val parseValue = FormatUtils.parseFloat(match.group(1))
        return if (parseValue == null) null else result * parseValue
    }

    fun toLong(): Long? {
        if (FormatUtils.isNull(mBaseText)) {
            return null
        }
        cleanDirty()
        val match = NUMERIC_REGEX.matcher(mBaseText!!)
        if (!match.find()) {
            return null
        }
        val parseValue = FormatUtils.parseLong(match.group(1))
        return if (parseValue == null) null else result * parseValue
    }

    fun toInteger(): Int? {
        if (FormatUtils.isNull(mBaseText)) {
            return null
        }
        cleanDirty()
        val match = NUMERIC_REGEX.matcher(mBaseText!!)
        if (!match.find()) {
            return null
        }
        val parseValue = FormatUtils.parseInt(match.group(1))
        return if (parseValue == null) null else (result * parseValue).toInt()
    }

    companion object {
        @JvmField
        var FLOAT_REGEX: Pattern = Pattern.compile("([-]?[\\d]*\\.\\d*)")

        @JvmField
        var NUMERIC_REGEX: Pattern = Pattern.compile("([-]?[\\d]+)")
    }
}
