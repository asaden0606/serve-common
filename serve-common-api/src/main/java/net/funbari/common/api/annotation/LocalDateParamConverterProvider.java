package net.funbari.common.api.annotation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.time.LocalDate;

import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

import net.funbari.common.api.utils.LocalDateParser;

@Provider
public class LocalDateParamConverterProvider implements ParamConverterProvider {

    private static final ParamConverter<LocalDate> CONVERTER = new ParamConverter<>() {
        @Override
        public LocalDate fromString(String value) {
            if (value == null || value.trim().isEmpty()) {
                return null;
            }
            return LocalDateParser.parseTrimmed(value);
        }

        @Override
        public String toString(LocalDate value) {
            return (value == null) ? "" : value.toString();
        }
    };

    @Override
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
        if (LocalDate.class.equals(rawType)) {
            return (ParamConverter<T>) CONVERTER;
        }
        return null;
    }
}
