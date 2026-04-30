package com.example.SecondStore.config;

import com.baomidou.mybatisplus.extension.api.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private R failed(String message) {
        return R.failed(message);
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class
    })
    public R handleBadRequest(Exception e) {
        log.warn("Bad request: {}", e.getMessage());
        return failed("请求参数不合法");
    }

    @ExceptionHandler(IllegalStateException.class)
    public R handleIllegalState(IllegalStateException e) {
        log.warn("Illegal state: {}", e.getMessage());
        String message = e.getMessage();
        if (message == null || message.trim().isEmpty()) {
            message = "当前操作状态不合法";
        }
        return failed(message);
    }

    @ExceptionHandler(DataAccessException.class)
    public R handleDatabaseException(DataAccessException e) {
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(e);
        log.error("Database error: {}", rootCause == null ? e.getMessage() : rootCause.getMessage(), e);
        return failed("数据库操作失败");
    }

    @ExceptionHandler(Exception.class)
    public R handleException(Exception e) {
        log.error("Unhandled exception", e);
        return failed("服务器异常，请稍后再试");
    }
}
