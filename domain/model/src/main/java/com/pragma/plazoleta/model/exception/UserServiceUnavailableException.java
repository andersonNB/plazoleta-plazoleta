package com.pragma.plazoleta.model.exception;

//usuario caido
public class UserServiceUnavailableException extends BusinessException {
    public UserServiceUnavailableException(String message) {
        super(message);
    }
}
