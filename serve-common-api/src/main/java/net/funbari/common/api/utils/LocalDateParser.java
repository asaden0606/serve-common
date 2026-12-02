package net.funbari.common.api.utils;

import java.time.LocalDate;

public final class LocalDateParser {
    private LocalDateParser() {
    }

    public static LocalDate parseTrimmed(String value) {
        return LocalDate.parse(value.trim());
    }
}
