package net.funbari.common.api.annotation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collection;
import java.util.List;

import org.junit.Test;

public class CORSFilterTest {

    @Test
    public void isAllowedOriginValidatesDefaultAndExtraOrigins() {
        var filter = new CORSFilter() {
            @Override
            protected Collection<String> getExtraAllowedOrigins() {
                return List.of("https://app.example.com");
            }
        };

        assertTrue(filter.isAllowedOrigin("http://localhost:3001"));
        assertTrue(filter.isAllowedOrigin("https://app.example.com"));
        assertFalse(filter.isAllowedOrigin("https://evil.example.com"));
        assertFalse(filter.isAllowedOrigin(null));
    }
}
