package net.funbari.common.utils;

import java.util.HashMap;
import java.util.Map;

public class ServletUtils {
	public static HashMap<String, String[]> cloneMaps(Map<String, String[]> inMaps) {
		var result = new HashMap<String, String[]>();
		result.putAll(inMaps);
		return result;
	}

	private static String escapeHtmlAttribute(String value) {
		if (value == null) {
			return "";
		}
		return value
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&#39;");
	}

	public static String getParamterMap(Map<String, String[]> inMaps) {
		var builder = new StringBuilder();
		for (var entry : inMaps.entrySet()) {
			var values = entry.getValue();
			if (values == null || values.length == 0) {
				continue;
			}
			var hidden = "<input type='hidden' name='$NAME' value='$VALUE'/>";
			hidden = hidden.replace("$NAME", escapeHtmlAttribute(entry.getKey()));
			hidden = hidden.replace("$VALUE", escapeHtmlAttribute(values[0]));
			builder.append(hidden);
		}

		return builder.toString();
	}

}
