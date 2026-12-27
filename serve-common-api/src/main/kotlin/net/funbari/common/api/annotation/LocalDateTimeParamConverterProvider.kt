package net.funbari.common.api.annotation

import jakarta.ws.rs.ext.ParamConverter
import jakarta.ws.rs.ext.ParamConverterProvider
import jakarta.ws.rs.ext.Provider
import java.lang.reflect.Type
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Provider
open class LocalDateTimeParamConverterProvider : ParamConverterProvider {
    companion object {
        private val CONVERTER: ParamConverter<LocalDateTime> = object : ParamConverter<LocalDateTime> {
            override fun fromString(value: String?): LocalDateTime? {
                if (value == null || value.trim().isEmpty()) {
                    return null
                }
                val formattedValue = value.trim().replace(" ", "T")
                return LocalDateTime.parse(formattedValue, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            }

            override fun toString(value: LocalDateTime?): String {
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
        if (LocalDateTime::class.java == rawType) {
            return CONVERTER as ParamConverter<T>
        }
        return null
    }
}
