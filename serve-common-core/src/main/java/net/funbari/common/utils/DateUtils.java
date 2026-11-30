package net.funbari.common.utils;

import java.time.LocalDate;

public class DateUtils {
	public static LocalDate max(LocalDate a, LocalDate b) {
		return a.isBefore(b) ? b : a;
	}

	public static LocalDate min(LocalDate a, LocalDate b) {
		return b.isBefore(a) ? b : a;
	}

}
