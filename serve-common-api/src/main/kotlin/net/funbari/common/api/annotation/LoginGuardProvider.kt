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
@LoginGuard
@Priority(Priorities.AUTHENTICATION)
open class LoginGuardProvider @Inject constructor(
    private val authService: AuthService
) : ContainerRequestFilter {

    @Throws(IOException::class)
    override fun filter(requestContext: ContainerRequestContext) {
        val authHeader = requestContext.getHeaderString("Authorization")
        val hasSession = authService.validateToken(authHeader)

        if (hasSession == null || !hasSession.isLogin) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"message\": \"Unauthorized\"}")
                    .build()
            )
        }
    }
}
