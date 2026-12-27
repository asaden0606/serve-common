package net.funbari.common.http

import org.junit.Assert.assertEquals
import org.junit.Test

class EzHttpClientServiceTest {

    @Test
    fun maskUrl_masksSensitiveQueryParameters() {
        assertEquals(
            "https://example.com/api?apikey=***&q=1",
            EzHttpClientService.maskUrl("https://example.com/api?apikey=secret123&q=1")
        )
        assertEquals(
            "https://example.com/api?token=***",
            EzHttpClientService.maskUrl("https://example.com/api?token=abc-xyz")
        )
        assertEquals("", EzHttpClientService.maskUrl(null))
    }
}
