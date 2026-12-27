package net.funbari.common.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.StringReader

class HTMLPathTest {

    @Test
    fun nodesCanSelectHtmlElementsThroughXhtmlPrefix() {
        val html = "<html><body><div>first</div><div>second</div></body></html>"
        val path = HTMLPath.ofReader(StringReader(html))

        assertEquals(listOf("first", "second"), path.nodes("//x:div"))
    }

    @Test
    fun nodeReturnsNullWhenNoElementMatches() {
        val html = "<html><body><div>first</div></body></html>"
        val path = HTMLPath.ofReader(StringReader(html))

        assertNull(path.node("//x:span"))
    }
}
