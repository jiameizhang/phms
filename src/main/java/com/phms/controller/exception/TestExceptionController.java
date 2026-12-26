package com.phms.controller.exception;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestExceptionController {

    @GetMapping("/test-exception")
    public String testException() {
        // 故意抛出一个异常
        throw new RuntimeException("这是测试异常");
    }
}

