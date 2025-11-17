package com.estatecenter.apigateway.filter;

import com.estatecenter.apigateway.dto.UserDto;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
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
                throw new RuntimeException("Missing auth information");
            }
            String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
            String[] parts = authHeader.split(" ");
            if (parts.length != 2 || !parts[0].equals("Bearer")) {
                throw new RuntimeException("Incorrect auth structure");
            }
            return webClient
                    .post()
                    .uri("http://user-service/users/validateToken?token=" + parts[1])
                    .retrieve()
                    .bodyToMono(UserDto.class)
                    .name("auth.validateToken")
                    .tap(Micrometer.observation(observationRegistry))
                    .flatMap(userDto -> {
                        exchange.getRequest()
                                .mutate()
                                .header("x-auth-user-id", String.valueOf(userDto.getId()));
                        return chain.filter(exchange);
                    })
                    .contextCapture();
        };
    }

    public static class Config {
    }
}
