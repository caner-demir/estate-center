package com.estatecenter.service.user.service;

import com.estatecenter.service.user.dto.UserDto;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Logger logger;
    private final Tracer tracer;

    public MailService(KafkaTemplate<String, String> kafkaTemplate, Logger logger, Tracer tracer) {
        this.kafkaTemplate = kafkaTemplate;
        this.logger = logger;
        this.tracer = tracer;
    }

    public void sendUserWelcomeMail(UserDto userDto) {
        Span newSpan = tracer.nextSpan().name("send-email").start();
        logger.info("Sending a creation email for {}", userDto.login());
        kafkaTemplate.send("mails", "user.creation: " + userDto.login());
        try (Tracer.SpanInScope ws = tracer.withSpan(newSpan.start())) {
            logger.info("Sending a creation email for {}", userDto.login());
            kafkaTemplate.send("mails", "user.creation: " + userDto.login());
        }
    }
}
