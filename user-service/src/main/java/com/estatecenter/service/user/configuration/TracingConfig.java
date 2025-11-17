package com.estatecenter.service.user.configuration;

import io.micrometer.observation.ObservationPredicate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.observation.ClientRequestObservationContext;

@Configuration
public class TracingConfig {

    @Bean
    public ObservationPredicate observationPredicate() {
        return (name, context) -> {
            if (context instanceof ClientRequestObservationContext clientContext) {
                String uri = clientContext.getCarrier().getURI().toString();
                if (uri.contains("eureka") || uri.contains(":8761")) {
                    return false;
                }
            }
            return true;
        };
    }
}
