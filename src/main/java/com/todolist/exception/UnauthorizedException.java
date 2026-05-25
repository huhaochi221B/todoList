package com.todolist.exception;

public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(1001, message);
    }
}
