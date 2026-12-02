package net.funbari.common.api.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

@Provider
public class LocalDateTimeParamConverterProvider implements ParamConverterProvider {

    private static final ParamConverter<LocalDateTime> CONVERTER = new ParamConverter<>() {
        @Override
        public LocalDateTime fromString(String value) {
            if (value == null || value.trim().isEmpty()) {
                return null;
            }
            String formattedValue = value.trim().replace(" ", "T");
            return LocalDateTime.parse(formattedValue, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        @Override
        public String toString(LocalDateTime value) {
            return (value == null) ? "" : value.toString();
        }
    };

    @Override
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
        if (LocalDateTime.class.equals(rawType)) {
            return (ParamConverter<T>) CONVERTER;
        }
        return null;
    }
}
