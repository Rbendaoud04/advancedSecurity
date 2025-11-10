package com.rbd.advancedsecurity.exception.jwtExceptions;

public class JwtTokenMissingException extends JwtTokenException {
    public JwtTokenMissingException(String message) {
        super(message);
    }
}
