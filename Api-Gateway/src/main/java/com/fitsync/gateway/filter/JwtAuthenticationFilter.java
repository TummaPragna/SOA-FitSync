
package com.fitsync.gateway.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.fitsync.gateway.service.JwtValidationService;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtValidationService jwtValidationService;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path = exchange.getRequest()
                .getURI()
                .getPath();

        String method = exchange.getRequest()
                .getMethod()
                .name();

        // Allow public authentication endpoints
        if (path.equals("/api/auth/register")
                || path.equals("/api/auth/login")) {
            return chain.filter(exchange);
        }

        // Read Authorization header
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        // Check token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            String token = authHeader.substring(7);

            // Validate JWT
            String email = jwtValidationService.extractEmail(token);
            String role = jwtValidationService.extractRole(token);

            if (email == null || role == null) {
                exchange.getResponse()
                        .setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            final String userRole = role.trim().toUpperCase();

            String normalizedRole = userRole.startsWith("ROLE_")
                    ? userRole.substring(5)
                    : userRole;
            boolean adminOnly =
                    method.equals("DELETE")
                    || (method.equals("POST")
                        && (path.equals("/api/membership-plans")
                            || path.equals("/api/trainers")
                            || path.equals("/api/trainer-assignments")))
                    || (method.equals("PUT")
                        && (path.startsWith("/api/membership-plans/")
                            || path.startsWith("/api/trainers/")
                            || path.startsWith("/api/trainer-assignments/")));
            // Reject non-admin users from admin-only operations
            if (adminOnly && !normalizedRole.equals("ADMIN")) {
                exchange.getResponse()
                        .setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            // Add authenticated user information
            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(exchange.getRequest().mutate()
                            .headers(headers -> {
                                headers.set("X-Authenticated-User", email);
                                headers.set("X-Authenticated-Role", userRole);
                            })
                            .build())
                    .build();

            return chain.filter(mutatedExchange);

        } catch (Exception e) {
            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
