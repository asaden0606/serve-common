package net.funbari.common.api.annotation

import jakarta.annotation.Priority
import jakarta.inject.Inject
import jakarta.ws.rs.Priorities
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.Provider
import net.funbari.common.auth.service.AuthService
import java.io.IOException

@Provider
@AdminGuard
@Priority(Priorities.AUTHENTICATION)
open class AdminGuardProvider @Inject constructor(
    private val authService: AuthService
) : ContainerRequestFilter {

    @Throws(IOException::class)
    override fun filter(requestContext: ContainerRequestContext) {
        val authHeader = requestContext.getHeaderString("Authorization")

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"message\": \"Unauthorized\"}")
                    .build()
            )
            return
        }

        val isAdmin = authService.validateAdminToken(authHeader)
        if (!isAdmin) {
            requestContext.abortWith(
                Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"message\": \"Forbidden: Admin role required\"}")
                    .build()
            )
        }
    }
}
