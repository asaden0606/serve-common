package net.funbari.common.api.annotation

import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.ext.Provider
import java.io.IOException

@Provider
open class CORSFilter : ContainerResponseFilter {
    companion object {
        private val DEFAULT_ALLOWED_ORIGINS: Set<String> = setOf(
            "http://localhost:5173",
            "http://localhost:8080",
            "http://localhost:3000",
            "http://localhost:3001",
            "http://127.0.0.1:5173",
            "http://127.0.0.1:8080"
        )

        private const val DEFAULT_ALLOWED_HEADERS =
            "origin, content-type, accept, authorization, x-auth-token"
    }

    protected open fun getExtraAllowedOrigins(): Collection<String> = emptyList()

    protected open fun getExtraAllowedHeaders(): String? = ""

    protected open fun isAllowedOrigin(origin: String?): Boolean {
        if (origin == null) {
            return false
        }
        if (DEFAULT_ALLOWED_ORIGINS.contains(origin)) {
            return true
        }
        for (extra in getExtraAllowedOrigins()) {
            if (extra.isNotBlank() && extra.trim().equals(origin, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    @Throws(IOException::class)
    override fun filter(
        requestContext: ContainerRequestContext,
        responseContext: ContainerResponseContext
    ) {
        val origin = requestContext.getHeaderString("Origin")

        if (origin != null && isAllowedOrigin(origin)) {
            val extraHeaders = getExtraAllowedHeaders()
            val allowedHeaders = if (!extraHeaders.isNullOrBlank()) {
                "$DEFAULT_ALLOWED_HEADERS, ${extraHeaders.trim()}"
            } else {
                DEFAULT_ALLOWED_HEADERS
            }

            responseContext.headers.add("Access-Control-Allow-Origin", origin)
            responseContext.headers.add("Access-Control-Allow-Credentials", "true")
            responseContext.headers.add("Access-Control-Allow-Headers", allowedHeaders)
            responseContext.headers.add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD")
            responseContext.headers.add("Vary", "Origin")
        }

        if ("OPTIONS".equals(requestContext.method, ignoreCase = true)) {
            responseContext.status = 200
        }
    }
}
