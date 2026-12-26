package com.phms.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 捕获所有未处理异常
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<String> handleAllException(HttpServletRequest request, Exception ex) {
        // 这里你可以定义统一异常格式，比如JSON
        String path = request.getRequestURI();
        String message = String.format("请求路径 %s 出现异常：%s", path, ex.getMessage());

        // 记录日志，方便排查（可用日志框架）
        ex.printStackTrace();

        // 返回json格式错误信息，状态码500
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(message);
    }

    // 示例：单独处理业务自定义异常
    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public ResponseEntity<String> handleBusinessException(BusinessException ex) {
        // 业务异常返回400
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("业务异常：" + ex.getMessage());
    }
}
