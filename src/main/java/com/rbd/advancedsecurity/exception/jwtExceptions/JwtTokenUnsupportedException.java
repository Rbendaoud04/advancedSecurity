package com.rbd.advancedsecurity.exception.jwtExceptions;

public class JwtTokenUnsupportedException extends JwtTokenException {
    public JwtTokenUnsupportedException(String message) {
        super(message);
    }

    public JwtTokenUnsupportedException(String message, Throwable cause) {
        super(message, cause);
    }
}