package com.estatecenter.apigateway.filter;

import com.estatecenter.apigateway.dto.UserDto;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.function.Function;

@Component
public class AuthBeforeFilterFunction {

    private final RestClient restClient;

    public AuthBeforeFilterFunction(RestClient restClient) {
        this.restClient = restClient;
    }

    public Function<ServerRequest, ServerRequest> apply() {
        return request -> {
            if (!request.headers().asHttpHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                throw new UnauthorizedException("Missing authorization header");
            }

            String authHeader = request.headers().firstHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new UnauthorizedException("Invalid authorization header");
            }

            String token = authHeader.substring(7);

            try {
                UserDto userDto = restClient.post()
                        .uri("http://user-service/users/validateToken?token=" + token)
                        .retrieve()
                        .body(UserDto.class);

                if (userDto == null) {
                    throw new UnauthorizedException("Invalid token");
                }

                return ServerRequest.from(request)
                        .header("x-auth-user-id", String.valueOf(userDto.getId()))
                        .build();
            } catch (Exception e) {
                throw new UnauthorizedException("Token validation failed");
            }
        };
    }

    public static class UnauthorizedException extends RuntimeException {
        public UnauthorizedException(String message) {
            super(message);
        }
    }
}
