package com.estatecenter.test.controller;

import com.estatecenter.test.feign.TestFeign;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("authenticatedUser")
public class AuthenticatedController {

    private final Logger logger;
    private final TestFeign testFeign;

    public AuthenticatedController(Logger logger, TestFeign testFeign) {
        this.logger = logger;
        this.testFeign = testFeign;
    }

    @GetMapping("/{name}")
    public String hello(@PathVariable String name) {
//        String hello = testFeign.hello(name);
        return "hellllo " + name;
    }

    @Scheduled(fixedDelay = 1000)
    public void scheduled() {
        logger.info("hello world");
    }
}
