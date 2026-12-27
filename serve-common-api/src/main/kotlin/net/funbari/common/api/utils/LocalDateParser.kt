package net.funbari.common.api.utils

import java.time.LocalDate

object LocalDateParser {
    @JvmStatic
    fun parseTrimmed(value: String): LocalDate {
        return LocalDate.parse(value.trim())
    }
}
