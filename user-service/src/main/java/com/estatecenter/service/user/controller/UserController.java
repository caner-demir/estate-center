package com.estatecenter.service.user.controller;

import com.estatecenter.service.user.dto.CredentialsDto;
import com.estatecenter.service.user.dto.UserCreationDto;
import com.estatecenter.service.user.dto.UserDto;
import com.estatecenter.service.user.service.MailService;
import com.estatecenter.service.user.service.UserService;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("users")
public class UserController {

    private final UserService userService;
    private final MailService mailService;
    private final Logger logger;
    private final Tracer tracer;

    public UserController(UserService userService, MailService mailService, Logger logger, Tracer tracer) {
        this.userService = userService;
        this.mailService = mailService;
        this.logger = logger;
        this.tracer = tracer;
    }

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashed = encoder.encode("1234");
        System.out.println(hashed);
    }

    @PostMapping("/signIn")
    public ResponseEntity<UserDto> signIn(@RequestBody CredentialsDto credentialsDto) {
        logger.info("Trying to login {}", credentialsDto.login());
//        Span newSpan = tracer.nextSpan().name("sign-in").start();
//        try (Tracer.SpanInScope ws = tracer.withSpan(newSpan.start())) {
//            logger.error("Signing in!!!....");
//        }
        return ResponseEntity.ok(userService.signIn(credentialsDto));
    }

    @PostMapping("/validateToken")
    public ResponseEntity<UserDto> validate(@RequestParam String token) {
        logger.info("Trying to validate token {}", token);
        Span newSpan = tracer.nextSpan().name("validate").start();
        try (Tracer.SpanInScope ws = tracer.withSpan(newSpan)) {
            logger.info("Validating token!!!....");
            return ResponseEntity.ok(userService.validateToken(token));
        } finally {
            newSpan.end();
        }
    }

    @PostMapping("/signUp")
    public ResponseEntity<UserDto> signUp(@RequestBody UserCreationDto userCreationDto) {
        logger.info("Creating new user {}", userCreationDto.login());
        UserDto user = userService.signUp(userCreationDto);
        mailService.sendUserWelcomeMail(user);
        return ResponseEntity.ok(user);
    }
}
