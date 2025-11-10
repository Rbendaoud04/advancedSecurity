package com.rbd.advancedsecurity.exception.jwtExceptions;

public class JwtTokenInvalidSignatureException extends JwtTokenException {
    public JwtTokenInvalidSignatureException(String message) {
        super(message);
    }

    public JwtTokenInvalidSignatureException(String message, Throwable cause) {
        super(message, cause);
    }
}