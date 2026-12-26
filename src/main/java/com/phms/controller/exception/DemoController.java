package com.phms.controller.exception;

import com.phms.exception.BusinessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/test")
    public String test() {
        if (true) {
            throw new BusinessException("业务错误示例");
        }
        return "正常返回";
    }

    // 仅此控制器异常处理示例
    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex) {
        return "控制器捕获到业务异常：" + ex.getMessage();
    }
}
