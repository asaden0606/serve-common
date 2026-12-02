package net.funbari.common.api.annotation;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CORSFilter implements ContainerResponseFilter {

    private static final Set<String> DEFAULT_ALLOWED_ORIGINS = Set.of(
        "http://localhost:5173",
        "http://localhost:8080",
        "http://localhost:3000",
        "http://localhost:3001",
        "http://127.0.0.1:5173",
        "http://127.0.0.1:8080"
    );

    private static final String DEFAULT_ALLOWED_HEADERS =
        "origin, content-type, accept, authorization, x-auth-token";

    protected Collection<String> getExtraAllowedOrigins() {
        return Collections.emptyList();
    }

    protected String getExtraAllowedHeaders() {
        return "";
    }

    protected boolean isAllowedOrigin(String origin) {
        if (origin == null) {
            return false;
        }
        if (DEFAULT_ALLOWED_ORIGINS.contains(origin)) {
            return true;
        }
        for (String extra : getExtraAllowedOrigins()) {
            if (extra != null && !extra.isBlank() && extra.trim().equalsIgnoreCase(origin)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        String origin = requestContext.getHeaderString("Origin");

        if (origin != null && isAllowedOrigin(origin)) {
            String extraHeaders = getExtraAllowedHeaders();
            String allowedHeaders = (extraHeaders != null && !extraHeaders.isBlank())
                    ? DEFAULT_ALLOWED_HEADERS + ", " + extraHeaders.trim()
                    : DEFAULT_ALLOWED_HEADERS;

            responseContext.getHeaders().add("Access-Control-Allow-Origin", origin);
            responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
            responseContext.getHeaders().add("Access-Control-Allow-Headers", allowedHeaders);
            responseContext.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
            responseContext.getHeaders().add("Vary", "Origin");
        }

        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            responseContext.setStatus(200);
        }
    }
}
