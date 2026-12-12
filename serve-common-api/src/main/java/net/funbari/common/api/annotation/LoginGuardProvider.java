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
@LoginGuard
@Priority(Priorities.AUTHENTICATION)
public class LoginGuardProvider implements ContainerRequestFilter {

    private final AuthService authService;

    @Inject
    public LoginGuardProvider(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String authHeader = requestContext.getHeaderString("Authorization");
        var hasSession = authService.validateToken(authHeader);

        if (hasSession == null || !hasSession.isLogin()) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"message\": \"Unauthorized\"}")
                        .build()
            );
        }
    }
}
