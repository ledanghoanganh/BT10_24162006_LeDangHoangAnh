package com.hoanganh.baitap10.exception;

public class JwtRevokedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JwtRevokedException(String message) {
        super(message);
    }

    public JwtRevokedException(String message, Throwable cause) {
        super(message, cause);
    }
}
