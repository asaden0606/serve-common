package net.funbari.common.utils;

import java.util.HashMap;
import java.util.Map;

public class ServletUtils {
	public static HashMap<String, String[]> cloneMaps(Map<String, String[]> inMaps) {
		var result = new HashMap<String, String[]>();
		result.putAll(inMaps);
		return result;
	}

	public static String getParamterMap(Map<String, String[]> inMaps) {
		var builder = new StringBuilder();
		for (var entry : inMaps.entrySet()) {
			var hidden = "<input type='hidden' name='$NAME' value='$VALUE'/>";
			hidden = hidden.replace("$NAME", entry.getKey());
			hidden = hidden.replace("$VALUE", entry.getValue()[0]);
			builder.append(hidden);
		}

		return builder.toString();
	}

}
