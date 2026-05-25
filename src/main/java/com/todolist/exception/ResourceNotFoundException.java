package com.todolist.exception;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Object id) {
        super(3001, resource + " not found with id: " + id);
    }
}
