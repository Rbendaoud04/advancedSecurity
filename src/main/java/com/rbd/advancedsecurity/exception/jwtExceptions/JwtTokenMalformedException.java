package com.rbd.advancedsecurity.exception.jwtExceptions;

public class JwtTokenMalformedException extends JwtTokenException {
    public JwtTokenMalformedException(String message) {
        super(message);
    }

    public JwtTokenMalformedException(String message, Throwable cause) {
        super(message, cause);
    }
}
