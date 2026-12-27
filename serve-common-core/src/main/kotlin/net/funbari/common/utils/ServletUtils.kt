package net.funbari.common.utils

import java.util.HashMap

open class ServletUtils {
    companion object {
        @JvmStatic
        fun cloneMaps(inMaps: Map<String, Array<String>>): HashMap<String, Array<String>> {
            val result = HashMap<String, Array<String>>()
            result.putAll(inMaps)
            return result
        }

        private fun escapeHtmlAttribute(value: String?): String {
            if (value == null) {
                return ""
            }
            return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
        }

        @JvmStatic
        fun getParamterMap(inMaps: Map<String, Array<String>>): String {
            val builder = StringBuilder()
            for (entry in inMaps.entries) {
                val values = entry.value
                if (values.isEmpty()) {
                    continue
                }
                var hidden = "<input type='hidden' name='\$NAME' value='\$VALUE'/>"
                hidden = hidden.replace("\$NAME", escapeHtmlAttribute(entry.key))
                hidden = hidden.replace("\$VALUE", escapeHtmlAttribute(values[0]))
                builder.append(hidden)
            }

            return builder.toString()
        }
    }
}
