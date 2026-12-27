package net.funbari.common.api.annotation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CORSFilterTest {

    @Test
    fun isAllowedOriginValidatesDefaultAndExtraOrigins() {
        val filter = object : CORSFilter() {
            override fun getExtraAllowedOrigins(): Collection<String> = listOf("https://app.example.com")

            fun check(origin: String?): Boolean = isAllowedOrigin(origin)
        }

        assertTrue(filter.check("http://localhost:3001"))
        assertTrue(filter.check("https://app.example.com"))
        assertFalse(filter.check("https://evil.example.com"))
        assertFalse(filter.check(null))
    }
}
