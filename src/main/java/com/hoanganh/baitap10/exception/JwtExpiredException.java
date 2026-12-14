package com.hoanganh.baitap10.exception;

public class JwtExpiredException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JwtExpiredException(String message) {
        super(message);
    }

    public JwtExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}
