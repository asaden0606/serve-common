package net.funbari.common.api.annotation

import jakarta.ws.rs.ext.ParamConverter
import jakarta.ws.rs.ext.ParamConverterProvider
import jakarta.ws.rs.ext.Provider
import net.funbari.common.api.utils.LocalDateParser
import java.lang.reflect.Type
import java.time.LocalDate

@Provider
open class LocalDateParamConverterProvider : ParamConverterProvider {
    companion object {
        private val CONVERTER: ParamConverter<LocalDate> = object : ParamConverter<LocalDate> {
            override fun fromString(value: String?): LocalDate? {
                if (value == null || value.trim().isEmpty()) {
                    return null
                }
                return LocalDateParser.parseTrimmed(value)
            }

            override fun toString(value: LocalDate?): String {
                return value?.toString() ?: ""
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> getConverter(
        rawType: Class<T>,
        genericType: Type?,
        annotations: Array<Annotation>?
    ): ParamConverter<T>? {
        if (LocalDate::class.java == rawType) {
            return CONVERTER as ParamConverter<T>
        }
        return null
    }
}
