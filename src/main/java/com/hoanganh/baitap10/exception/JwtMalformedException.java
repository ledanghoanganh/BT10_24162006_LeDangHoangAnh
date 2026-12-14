package com.hoanganh.baitap10.exception;

public class JwtMalformedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JwtMalformedException(String message) {
        super(message);
    }

    public JwtMalformedException(String message, Throwable cause) {
        super(message, cause);
    }
}
