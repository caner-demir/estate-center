package com.estatecenter.apigateway.config;

import com.estatecenter.apigateway.filter.AuthBeforeFilterFunction;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.rewritePath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@Configuration
public class RouteConfiguration {

    private final AuthBeforeFilterFunction authFilter;

    public RouteConfiguration(AuthBeforeFilterFunction authFilter) {
        this.authFilter = authFilter;
    }

    @Bean
    public RouterFunction<ServerResponse> testServiceRoute() {
        return route("test-service")
                .GET("/authenticatedUser/**", http("http://test-service"))
                .before(authFilter.apply())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> userServiceAuthenticatedRoute() {
        return route("user-service-authenticated")
                .POST("/users/userInfo", http("http://user-service"))
                .before(authFilter.apply())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> userServicePublicRoute() {
        return route("user-service-public")
                .POST("/users/signIn", http("http://user-service"))
                .POST("/users/signUp", http("http://user-service"))
                .POST("/users/validateToken", http("http://user-service"))
                .build();
    }


}
