package net.funbari.common.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.io.StringReader;
import java.util.List;

import org.junit.Test;

public class HTMLPathTest {

    @Test
    public void nodesCanSelectHtmlElementsThroughXhtmlPrefix() {
        var html = "<html><body><div>first</div><div>second</div></body></html>";
        var path = HTMLPath.ofReader(new StringReader(html));

        assertEquals(List.of("first", "second"), path.nodes("//x:div"));
    }

    @Test
    public void nodeReturnsNullWhenNoElementMatches() {
        var html = "<html><body><div>first</div></body></html>";
        var path = HTMLPath.ofReader(new StringReader(html));

        assertNull(path.node("//x:span"));
    }
}
