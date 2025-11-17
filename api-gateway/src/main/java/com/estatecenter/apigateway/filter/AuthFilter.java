package com.estatecenter.apigateway.filter;

import com.estatecenter.apigateway.dto.UserDto;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.observability.micrometer.Micrometer;
import reactor.core.publisher.Mono;

@Component
public class AuthFilter extends AbstractGatewayFilterFactory<AuthFilter.Config> {

    private final WebClient webClient;
    private final ObservationRegistry observationRegistry;

    public AuthFilter(WebClient webClient, ObservationRegistry observationRegistry) {
        super(Config.class);
        this.webClient = webClient;
        this.observationRegistry = observationRegistry;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
            String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
            String[] parts = authHeader.split(" ");
            if (parts.length != 2 || !parts[0].equals("Bearer")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
            return webClient
                    .post()
                    .uri("http://user-service/users/validateToken?token=" + parts[1])
                    .retrieve()
                    .onStatus(status -> status.isError(), 
                            response -> Mono.error(new RuntimeException("Token validation failed")))
                    .bodyToMono(UserDto.class)
                    .name("auth.validateToken")
                    .tap(Micrometer.observation(observationRegistry))
                    .flatMap(userDto -> {
                        ServerWebExchange mutatedExchange = exchange.mutate()
                                .request(exchange.getRequest().mutate()
                                        .header("x-auth-user-id", String.valueOf(userDto.getId()))
                                        .build())
                                .build();
                        return chain.filter(mutatedExchange);
                    })
                    .onErrorResume(error -> {
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return exchange.getResponse().setComplete();
                    })
                    .contextCapture();
        };
    }

    public static class Config {
    }
}
