package com.estatecenter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.ResponseCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import java.security.Principal;

@Component
public class TestFilter extends AbstractGatewayFilterFactory<TestFilter.Config> {

    private final WebClient.Builder webClientBuilder;

    public TestFilter(WebClient.Builder webClientBuilder) {
        super(Config.class);
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public GatewayFilter apply(Config config) {
        System.out.println("hello");
        return (exchange, chain) -> {
            exchange.getResponse().getCookies()
                    .add("welcoming-message", ResponseCookie.from("welcoming-message", "welcoming-message").build());
//            ServerWebExchange newExchange = exchange.mutate().request(request).build();
            return chain.filter(exchange);
        };
    }

    public record Config() {

    }
}
