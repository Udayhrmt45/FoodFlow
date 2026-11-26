package com.foodordering.food_ordering_backend.security;

import com.foodordering.food_ordering_backend.exception.UnauthorizedException;
import com.foodordering.food_ordering_backend.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class BearerTokenAuthenticationInterceptor
        implements HandlerInterceptor {

    private final AuthenticationService authenticationService;

    public BearerTokenAuthenticationInterceptor(
            AuthenticationService authenticationService) {

        this.authenticationService = authenticationService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler) {

        String authorizationHeader = request.getHeader("Authorization");
        boolean isPublic = isPublicRequest(request);

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            if (isPublic) {
                return true;
            }

            if (authorizationHeader == null) {
                throw new UnauthorizedException(
                        "Authentication is required",
                        "AUTHENTICATION_REQUIRED");
            }

            throw new UnauthorizedException(
                    "Invalid authentication type",
                    "INVALID_AUTHENTICATION_TYPE");
        }

        String token = authorizationHeader.substring(7).trim();

        if (token.isEmpty()) {
            if (isPublic) {
                return true;
            }

            throw new UnauthorizedException(
                    "Authentication token is required",
                    "TOKEN_REQUIRED");
        }

        try {
            AuthenticatedUser authenticatedUser = authenticationService.authenticateToken(token);

            request.setAttribute(
                    "authenticatedUser",
                    authenticatedUser);
        } catch (UnauthorizedException ex) {
            if (!isPublic) {
                throw ex;
            }
        }

        return true;
    }

    private boolean isPublicRequest(HttpServletRequest request) {

        String method = request.getMethod();
        String path = request.getRequestURI();

        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        // Public auth & registration endpoints
        if ("POST".equalsIgnoreCase(method)) {
            if (path.equals("/api/auth/login") || path.equals("/api/users/register")
                    || path.equals("/api/users/register/restaurant-owner")) {
                return true;
            }
        }

        // Public read-only browsing endpoints
        if ("GET".equalsIgnoreCase(method)) {
            if (path.equals("/api/restaurants/me") || path.equals("/api/restaurants/dashboard")) {
                return false;
            }
            if (path.startsWith("/api/food-categories") ||
                    path.startsWith("/api/restaurants") ||
                    path.startsWith("/api/menus") ||
                    path.startsWith("/api/menu-categories") ||
                    path.startsWith("/api/food-items")) {
                return true;
            }
        }

        // Public Swagger and API documentation endpoints
        if (path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") || path.equals("/swagger-ui.html")) {
            return true;
        }

        return false;
    }
}
