package com.todolist.exception;

public class AIServiceException extends BusinessException {

    public AIServiceException(String message) {
        super(5001, message);
    }

    public AIServiceException(String message, Throwable cause) {
        super(5001, message);
        initCause(cause);
    }
}
