package net.funbari.common.utils

import java.time.LocalDate

open class DateUtils {
    companion object {
        @JvmStatic
        fun max(a: LocalDate, b: LocalDate): LocalDate {
            return if (a.isBefore(b)) b else a
        }

        @JvmStatic
        fun min(a: LocalDate, b: LocalDate): LocalDate {
            return if (b.isBefore(a)) b else a
        }
    }
}
