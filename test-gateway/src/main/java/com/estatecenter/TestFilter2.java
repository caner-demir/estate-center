package com.estatecenter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class TestFilter2 implements GatewayFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        System.out.println("hello");
//        ServerHttpRequest request = exchange.getRequest().mutate().header("welcoming-message", "asa").build();
//        return chain.filter(exchange.mutate().request(request).build());
        ServerHttpRequest request = exchange.getRequest()
                .mutate()
                .header("x-jwt-assertion", "hello world")
                .build();
        ServerWebExchange exchange1 = exchange.mutate().request(request).build();
        return chain.filter(exchange1);
    }
}
