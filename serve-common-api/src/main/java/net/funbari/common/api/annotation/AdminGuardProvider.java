package net.funbari.common.api.annotation;

import java.io.IOException;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import net.funbari.common.auth.service.AuthService;

@Provider
@AdminGuard
@Priority(Priorities.AUTHENTICATION)
public class AdminGuardProvider implements ContainerRequestFilter {

    private final AuthService authService;

    @Inject
    public AdminGuardProvider(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String authHeader = requestContext.getHeaderString("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"message\": \"Unauthorized\"}")
                        .build()
            );
            return;
        }

        boolean isAdmin = authService.validateAdminToken(authHeader);
        if (!isAdmin) {
            requestContext.abortWith(
                Response.status(Response.Status.FORBIDDEN)
                        .entity("{\"message\": \"Forbidden: Admin role required\"}")
                        .build()
            );
        }
    }
}
