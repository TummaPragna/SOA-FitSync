
package com.fitsync.gateway;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;

import com.fitsync.gateway.filter.JwtAuthenticationFilter;
import com.fitsync.gateway.service.GatewayService;
import com.fitsync.gateway.service.JwtValidationService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class ApiGatewayTest {

    @Mock
    private JwtValidationService jwtValidationService;

    private JwtAuthenticationFilter filter;

    private final GatewayService gatewayService = new GatewayService();

    private static final String EMAIL = "admin@fitsync.com";

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter();

        ReflectionTestUtils.setField(
                filter,
                "jwtValidationService",
                jwtValidationService
        );
    }

    // 1. Test Gateway health status
    @Test
    void testGatewayHealth() {

        String result = gatewayService.getHealthStatus();

        assertEquals(
                "FitSync API Gateway is running successfully!",
                result
        );
    }

    // 2. Public registration endpoint should not require JWT
    @Test
    void testPublicRegisterEndpoint() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.post("/api/auth/register")
                );

        AtomicReference<ServerWebExchange> forwarded =
                new AtomicReference<>();

        filter.filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();

        assertNotNull(forwarded.get());
        assertNull(exchange.getResponse().getStatusCode());
    }

    // 3. Public login endpoint should not require JWT
    @Test
    void testPublicLoginEndpoint() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.post("/api/auth/login")
                );

        AtomicReference<ServerWebExchange> forwarded =
                new AtomicReference<>();

        filter.filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();

        assertNotNull(forwarded.get());
        assertNull(exchange.getResponse().getStatusCode());
    }

    // 4. Request without token should return 401
    @Test
    void testMissingToken() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.get("/api/members")
                );

        filter.filter(exchange, e -> Mono.empty()).block();

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exchange.getResponse().getStatusCode()
        );
    }

    // 5. Invalid token should return 401
    @Test
    void testInvalidToken() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.get("/api/members")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer invalid-token"
                                )
                );

        when(jwtValidationService.extractEmail("invalid-token"))
                .thenThrow(new RuntimeException("Invalid JWT"));

        filter.filter(exchange, e -> Mono.empty()).block();

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exchange.getResponse().getStatusCode()
        );
    }

    // 6. Missing email claim should return 401
    @Test
    void testMissingEmailClaim() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.get("/api/members")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer test-token"
                                )
                );

        when(jwtValidationService.extractEmail("test-token"))
                .thenReturn(null);

        when(jwtValidationService.extractRole("test-token"))
                .thenReturn("MEMBER");

        filter.filter(exchange, e -> Mono.empty()).block();

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exchange.getResponse().getStatusCode()
        );
    }

    // 7. Missing role claim should return 401
    @Test
    void testMissingRoleClaim() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.get("/api/members")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer test-token"
                                )
                );

        when(jwtValidationService.extractEmail("test-token"))
                .thenReturn(EMAIL);

        when(jwtValidationService.extractRole("test-token"))
                .thenReturn(null);

        filter.filter(exchange, e -> Mono.empty()).block();

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exchange.getResponse().getStatusCode()
        );
    }

    // 8. MEMBER should not be allowed to create a trainer
    @Test
    void testMemberCannotCreateTrainer() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.post("/api/trainers")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer member-token"
                                )
                );

        when(jwtValidationService.extractEmail("member-token"))
                .thenReturn("member@fitsync.com");

        when(jwtValidationService.extractRole("member-token"))
                .thenReturn("MEMBER");

        filter.filter(exchange, e -> Mono.empty()).block();

        assertEquals(
                HttpStatus.FORBIDDEN,
                exchange.getResponse().getStatusCode()
        );
    }

    // 9. MEMBER should not be allowed to delete a member
    @Test
    void testMemberCannotDeleteMember() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.delete("/api/members/1")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer member-token"
                                )
                );

        when(jwtValidationService.extractEmail("member-token"))
                .thenReturn("member@fitsync.com");

        when(jwtValidationService.extractRole("member-token"))
                .thenReturn("MEMBER");

        filter.filter(exchange, e -> Mono.empty()).block();

        assertEquals(
                HttpStatus.FORBIDDEN,
                exchange.getResponse().getStatusCode()
        );
    }

    // 10. ADMIN should be allowed to create a trainer
    @Test
    void testAdminCanCreateTrainer() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.post("/api/trainers")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer admin-token"
                                )
                );

        when(jwtValidationService.extractEmail("admin-token"))
                .thenReturn(EMAIL);

        when(jwtValidationService.extractRole("admin-token"))
                .thenReturn("ADMIN");

        AtomicReference<ServerWebExchange> forwarded =
                new AtomicReference<>();

        filter.filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();

        assertNotNull(forwarded.get());
        assertEquals(
                EMAIL,
                forwarded.get().getRequest()
                        .getHeaders()
                        .getFirst("X-Authenticated-User")
        );

        assertEquals(
                "ADMIN",
                forwarded.get().getRequest()
                        .getHeaders()
                        .getFirst("X-Authenticated-Role")
        );
    }

    // 11. ADMIN should be allowed to delete a member
    @Test
    void testAdminCanDeleteMember() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.delete("/api/members/1")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer admin-token"
                                )
                );

        when(jwtValidationService.extractEmail("admin-token"))
                .thenReturn(EMAIL);

        when(jwtValidationService.extractRole("admin-token"))
                .thenReturn("ADMIN");

        AtomicReference<ServerWebExchange> forwarded =
                new AtomicReference<>();

        filter.filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();

        assertNotNull(forwarded.get());
    }

    // 12. ROLE_ADMIN should also be accepted
    @Test
    void testRoleAdminNormalization() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.post("/api/trainers")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer role-admin-token"
                                )
                );

        when(jwtValidationService.extractEmail("role-admin-token"))
                .thenReturn(EMAIL);

        when(jwtValidationService.extractRole("role-admin-token"))
                .thenReturn("ROLE_ADMIN");

        AtomicReference<ServerWebExchange> forwarded =
                new AtomicReference<>();

        filter.filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();

        assertNotNull(forwarded.get());
    }

    // 13. Normal authenticated MEMBER should access GET requests
    @Test
    void testMemberCanAccessGetRequest() {

        MockServerWebExchange exchange =
                MockServerWebExchange.from(
                        MockServerHttpRequest.get("/api/members")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer member-token"
                                )
                );

        when(jwtValidationService.extractEmail("member-token"))
                .thenReturn("member@fitsync.com");

        when(jwtValidationService.extractRole("member-token"))
                .thenReturn("MEMBER");

        AtomicReference<ServerWebExchange> forwarded =
                new AtomicReference<>();

        filter.filter(exchange, e -> {
            forwarded.set(e);
            return Mono.empty();
        }).block();

        assertNotNull(forwarded.get());

        assertEquals(
                "member@fitsync.com",
                forwarded.get().getRequest()
                        .getHeaders()
                        .getFirst("X-Authenticated-User")
        );
    }

    // 14. Check JWT validation and claim extraction
    @Test
    void testJwtValidationAndClaimExtraction() {

        String secret =
                "FitSyncGatewayTestingSecretKey123456789012345678901234567890";

        SecretKey key = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        String token = Jwts.builder()
                .subject(EMAIL)
                .claim("role", "ADMIN")
                .issuedAt(Date.from(Instant.now()))
                .expiration(
                        Date.from(Instant.now().plusSeconds(3600))
                )
                .signWith(key)
                .compact();

        JwtValidationService realService =
                new JwtValidationService();

        ReflectionTestUtils.setField(
                realService,
                "secret",
                secret
        );

        assertEquals(
                EMAIL,
                realService.extractEmail(token)
        );

        assertEquals(
                "ADMIN",
                realService.extractRole(token)
        );
    }

    // 15. Check filter execution order
    @Test
    void testFilterOrder() {

        assertEquals(-1, filter.getOrder());
    }
}
