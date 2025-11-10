package com.rbd.advancedsecurity.exception.jwtExceptions;

public class JwtTokenInvalidException extends JwtTokenException {
    public JwtTokenInvalidException(String message) {
        super(message);
    }

    public JwtTokenInvalidException(String message, Throwable cause) {
        super(message, cause);
    }
}