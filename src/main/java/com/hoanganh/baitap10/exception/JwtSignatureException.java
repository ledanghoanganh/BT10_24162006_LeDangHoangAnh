package com.hoanganh.baitap10.exception;

public class JwtSignatureException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JwtSignatureException(String message) {
        super(message);
    }

    public JwtSignatureException(String message, Throwable cause) {
        super(message, cause);
    }
}
