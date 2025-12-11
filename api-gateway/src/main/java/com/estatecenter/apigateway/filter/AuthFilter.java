//package com.estatecenter.apigateway.filter;
//
//import com.estatecenter.apigateway.dto.UserDto;
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Component;
//import org.springframework.web.reactive.function.client.WebClient;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//@Component
//public class AuthFilter extends AbstractGatewayFilterFactory<AuthFilter.Config> {
//
//    private final WebClient webClient;
//
//    public AuthFilter(WebClient webClient) {
//        super(Config.class);
//        this.webClient = webClient;
//    }
//
//    @Override
//    public GatewayFilter apply(Config config) {
//        return (exchange, chain) -> {
//            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
//                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//                return exchange.getResponse().setComplete();
//            }
//            String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
//            String[] parts = authHeader.split(" ");
//            if (parts.length != 2 || !parts[0].equals("Bearer")) {
//                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//                return exchange.getResponse().setComplete();
//            }
//            return webClient
//                    .post()
//                    .uri("http://user-service/users/validateToken?token=" + parts[1])
//                    .retrieve()
//                    .bodyToMono(UserDto.class)
//                    .flatMap(userDto -> {
//                        ServerWebExchange mutatedExchange = exchange.mutate()
//                                .request(exchange.getRequest().mutate()
//                                        .header("x-auth-user-id", String.valueOf(userDto.getId()))
//                                        .build())
//                                .build();
//                        return chain.filter(mutatedExchange);
//                    })
//                    .onErrorResume(ex -> unauthorized(exchange));
//        };
//    }
//
//    private Mono<Void> unauthorized(ServerWebExchange exchange) {
//        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//        return exchange.getResponse().setComplete();
//    }
//
//    public static class Config {
//    }
//}
