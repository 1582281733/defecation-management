package com.shulv.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApi(ApiException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValid(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(firstMessage(ex)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAny(Exception ex) {
        log.error("未处理异常", ex);
        return ResponseEntity.status(500).body(new ErrorResponse("服务繁忙，请稍后再试"));
    }

    private String firstMessage(MethodArgumentNotValidException ex) {
        if (ex.getBindingResult().getFieldError() == null
                || ex.getBindingResult().getFieldError().getDefaultMessage() == null) {
            return "请求参数不正确";
        }
        return ex.getBindingResult().getFieldError().getDefaultMessage();
    }
}
