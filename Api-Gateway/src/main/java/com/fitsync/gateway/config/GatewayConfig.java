
package com.fitsync.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {

        return builder.routes()

            // Auth Service
            .route("auth-service", r -> r
                .path("/api/auth/**")
                .uri("lb://AUTH-SERVICE"))

            // Member Service
            .route("member-service", r -> r
                .path("/api/members/**")
                .uri("lb://MEMBER-SERVICE"))

            // Subscription Plans
            .route("subscription-plans", r -> r
                .path("/api/membership-plans/**")
                .uri("lb://SUBSCRIPTION-SERVICE"))

            // Subscription Service
            .route("subscription-service", r -> r
                .path("/api/memberships/**")
                .uri("lb://SUBSCRIPTION-SERVICE"))

            // Attendance Service
            .route("attendance-service", r -> r
                .path("/api/attendance/**")
                .uri("lb://ATTENDANCE-SERVICE"))
            
            .route("trainer-service", r -> r
            	    .path("/api/trainers/**")
            	    .uri("lb://TRAINER-SERVICE"))

            	.route("trainer-assignment-service", r -> r
            	    .path("/api/trainer-assignments/**")
            	    .uri("lb://TRAINER-SERVICE"))

            .build();
    }
}
