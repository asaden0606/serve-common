package net.funbari.common.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServletUtilsTest {

    @Test
    fun getParamterMapEscapesHtmlAttributesAndSkipsEmptyValues() {
        val params = LinkedHashMap<String, Array<String>>()
        params["q"] = arrayOf("a' onclick='alert(1)")
        params["empty"] = emptyArray()
        params["x\"y"] = arrayOf("<script>&")

        val html = ServletUtils.getParamterMap(params)
        assertFalse(html.contains("empty"))
        assertTrue(html.contains("value='a&#39; onclick=&#39;alert(1)'"))
        assertTrue(html.contains("name='x&quot;y'"))
        assertTrue(html.contains("value='&lt;script&gt;&amp;'"))
        assertEquals(
            "<input type='hidden' name='q' value='a&#39; onclick=&#39;alert(1)'/><input type='hidden' name='x&quot;y' value='&lt;script&gt;&amp;'/>",
            html
        )
    }
}
