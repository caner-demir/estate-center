package com.estatecenter.test.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(name = "TEST-SERVICE-1")
public interface TestFeign {

    @RequestMapping("/{name}")
    String hello(@PathVariable String name);
}