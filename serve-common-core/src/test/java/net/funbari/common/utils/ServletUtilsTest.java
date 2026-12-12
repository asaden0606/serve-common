package net.funbari.common.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

public class ServletUtilsTest {

    @Test
    public void getParamterMapEscapesHtmlAttributesAndSkipsEmptyValues() {
        Map<String, String[]> params = new LinkedHashMap<>();
        params.put("q", new String[] { "a' onclick='alert(1)" });
        params.put("empty", new String[0]);
        params.put("x\"y", new String[] { "<script>&" });

        String html = ServletUtils.getParamterMap(params);
        assertFalse(html.contains("empty"));
        assertTrue(html.contains("value='a&#39; onclick=&#39;alert(1)'"));
        assertTrue(html.contains("name='x&quot;y'"));
        assertTrue(html.contains("value='&lt;script&gt;&amp;'"));
        assertEquals(
                "<input type='hidden' name='q' value='a&#39; onclick=&#39;alert(1)'/><input type='hidden' name='x&quot;y' value='&lt;script&gt;&amp;'/>",
                html);
    }
}
