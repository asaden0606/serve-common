package net.funbari.common.db

import java.time.LocalDate
import java.util.StringJoiner

open class Safe {
    companion object {
        @JvmStatic
        fun `val`(inDate: LocalDate?): String {
            if (inDate == null) {
                return "null"
            }

            return `val`(inDate.toString())
        }

        @JvmStatic
        fun `val`(inObj: Array<Int?>?): String {
            if (inObj == null) {
                return "null"
            }

            return arrayValue(inObj, "array [", "]")
        }

        @JvmStatic
        fun `val`(inValue: Array<Float?>?): String {
            if (inValue == null || inValue.isEmpty()) {
                return "null"
            }

            return arrayValue(inValue, "Array[", "]::real[]")
        }

        @JvmStatic
        fun `val`(inValue: Int?): String {
            return scalarValue(inValue)
        }

        @JvmStatic
        fun `val`(inValue: Float?): String {
            return scalarValue(inValue)
        }

        @JvmStatic
        fun `val`(inValue: Long?): String {
            return scalarValue(inValue)
        }

        @JvmStatic
        fun `val`(inValue: Double?): String {
            return scalarValue(inValue)
        }

        @JvmStatic
        fun `val`(inString: String?): String {
            if (inString == null) {
                return "null"
            }

            return "'" + removeQuotes(inString) + "'"
        }

        private fun scalarValue(inValue: Number?): String {
            return if (inValue == null) "null" else `val`(inValue.toString())
        }

        private fun arrayValue(values: Array<*>, prefix: String, suffix: String): String {
            val result = StringJoiner(",", prefix, suffix)
            for (value in values) {
                result.add(value.toString())
            }

            return result.toString()
        }

        @JvmStatic
        fun exp(inVal: Int?): String? {
            return scalarExpression(inVal)
        }

        @JvmStatic
        fun exp(inVal: Long?): String? {
            return scalarExpression(inVal)
        }

        @JvmStatic
        fun exp(inVal: Double?): String? {
            return scalarExpression(inVal)
        }

        @JvmStatic
        fun exp(inString: String?): String? {
            if (inString == null) {
                return null
            }

            return removeQuotes(inString)
        }

        private fun scalarExpression(inValue: Number?): String? {
            return if (inValue == null) null else exp(inValue.toString())
        }

        private fun removeQuotes(value: String): String {
            return value.replace("'", "")
        }
    }
}
