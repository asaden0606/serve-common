package net.funbari.common.utils

open class MathUtils {
    companion object {
        @JvmStatic
        fun increase(inCurrent: Float?, inOld: Float?): Float? {
            if (inCurrent == null || inOld == null || inOld == 0.0f) {
                return null
            }

            if (inCurrent < 0 && inOld < 0) {
                return 0.0f
            }

            val res = (inCurrent - inOld) / inOld
            return if (res.isFinite()) res else null
        }

        @JvmStatic
        fun multiply(a: Float?, b: Float?): Float? {
            if (a == null || b == null) {
                return null
            }

            return a * b
        }

        @JvmStatic
        fun multiply(a: Int?, b: Int?): Int? {
            if (a == null || b == null) {
                return null
            }

            return a * b
        }

        @JvmStatic
        fun devide(a: Float?, b: Float?): Float? {
            if (a == null || b == null || b.toDouble() == 0.0) {
                return null
            }

            return a / b
        }

        @JvmStatic
        fun add(a: Double?, b: Double?): Double? {
            if (a == null || b == null) {
                return null
            }

            return a + b
        }

        @JvmStatic
        fun add(a: Long?, b: Long?): Long? {
            if (a == null || b == null) {
                return null
            }

            return a + b
        }

        @JvmStatic
        fun add(a: Int?, b: Int?): Int? {
            if (a == null || b == null) {
                return null
            }

            return a + b
        }

        @JvmStatic
        fun add(a: Float?, b: Float?): Float? {
            if (a == null || b == null) {
                return null
            }

            return a + b
        }

        @JvmStatic
        fun calcKairi(current: Float?, avg: Float?): Float? {
            if (current == null || avg == null) {
                return null
            }
            if (avg == 0f) {
                return null
            }

            return (current - avg) / avg
        }

        @JvmStatic
        fun <T> powerset(set: List<T>): List<List<T>> {
            return powerset(set, 0, set.size)
        }

        @JvmStatic
        fun <T> powerset(set: List<T>, minSize: Int, inMaxSize: Int): List<List<T>> {
            val powerset = ArrayList<List<T>>()

            var i = 0
            while (i < Math.pow(2.0, set.size.toDouble())) {
                val subset = ArrayList<T>()

                var n = i
                var j = 0
                while (0 < n) {
                    if ((n and 1) == 1) {
                        subset.add(set[j])
                    }
                    j++
                    n = n shr 1
                }

                if (subset.size in minSize..inMaxSize) {
                    powerset.add(subset)
                }
                i++
            }

            return powerset
        }
    }
}
