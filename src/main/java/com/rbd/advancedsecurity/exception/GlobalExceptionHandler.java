package com.rbd.advancedsecurity.exception;

import com.rbd.advancedsecurity.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.UNAUTHORIZED,
                "Invalid username or password",
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.FORBIDDEN,
                "Access denied",
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }


    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse> handleUserNotFoundSpringSecurity(UsernameNotFoundException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.NOT_FOUND,
                "User not found",
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse> handleUserNotFoundCustom(UserNotFoundException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse> handleDuplicateResource(DuplicateResourceException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.CONFLICT,
                ex.getMessage(),
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ConfirmationNotFoundException.class)
    public ResponseEntity<ApiResponse> handleConfirmationNotFound(ConfirmationNotFoundException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EmailSendException.class)
    public ResponseEntity<ApiResponse> handleEmailSendException(EmailSendException ex, HttpServletRequest request) {
        ApiResponse response = ApiResponse.error(
                request.getRequestURI(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                ex
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }


}
