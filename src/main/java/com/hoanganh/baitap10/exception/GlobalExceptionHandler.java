package com.hoanganh.baitap10.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(JwtSignatureException.class)
    public ProblemDetail handleJwtSignature(JwtSignatureException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
        detail.setProperty("description", "The JWT signature is invalid");
        return detail;
    }

    @ExceptionHandler(JwtExpiredException.class)
    public ProblemDetail handleJwtExpired(JwtExpiredException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
        detail.setProperty("description", "The JWT token has expired");
        return detail;
    }

    @ExceptionHandler(JwtMalformedException.class)
    public ProblemDetail handleJwtMalformed(JwtMalformedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
        detail.setProperty("description", "The JWT token is invalid");
        return detail;
    }

    @ExceptionHandler(JwtRevokedException.class)
    public ProblemDetail handleJwtRevoked(JwtRevokedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
        detail.setProperty("description", "The JWT token has been revoked");
        return detail;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
        detail.setProperty("description", "The username or password is incorrect");
        return detail;
    }

    @ExceptionHandler(AccountStatusException.class)
    public ProblemDetail handleAccountStatus(AccountStatusException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), ex.getMessage());
        detail.setProperty("description", "The account is locked");
        return detail;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), ex.getMessage());
        detail.setProperty("description", "You are not authorized to access this resource");
        return detail;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
        detail.setProperty("description", "Authentication is required to access this resource");
        return detail;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        if (!isJwtApiRequest(request)) {
            throw ex;
        }
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(400), ex.getMessage());
        detail.setProperty("description", ex.getMessage());
        return detail;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        if (!isJwtApiRequest(request)) {
            throw ex;
        }
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(409), ex.getMostSpecificCause().getMessage());
        detail.setProperty("description", "Email or username already exists");
        return detail;
    }

    private boolean isJwtApiRequest(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        String uri = request.getRequestURI();
        return uri != null && (uri.startsWith("/auth/") || uri.equals("/users") || uri.startsWith("/users/"));
    }
}
