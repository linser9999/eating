package com.linser.handler;

import com.linser.exception.AccountLockedException;
import com.linser.exception.AccountNotFoundException;
import com.linser.exception.PasswordErrorException;
import com.linser.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理账号不存在异常
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public Result handleAccountNotFoundException(AccountNotFoundException ex) {
        log.error("账号不存在：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 处理密码错误异常
     */
    @ExceptionHandler(PasswordErrorException.class)
    public Result handlePasswordErrorException(PasswordErrorException ex) {
        log.error("密码错误：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 处理账号锁定异常
     */
    @ExceptionHandler(AccountLockedException.class)
    public Result handleAccountLockedException(AccountLockedException ex) {
        log.error("账号被锁定：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 处理所有其他异常
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception ex) {
        log.error("系统异常：{}", ex.getMessage(), ex);
        return Result.error("系统繁忙，请稍后再试");
    }
}
