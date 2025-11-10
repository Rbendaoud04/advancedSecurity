package com.rbd.advancedsecurity.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rbd.advancedsecurity.security.ApiAuthentication;
import com.rbd.advancedsecurity.security.jwt.JWTUtil;
import com.rbd.advancedsecurity.exception.jwtExceptions.*;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * JWT Authorization Filter with comprehensive error handling
 * Handles all possible JWT validation errors and provides consistent error responses
 */
@Component
@Slf4j
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    // Configurable skip patterns
    @Value("${jwt.filter.skip-patterns:/login,/api/v*/users/register,/swagger-ui/**,/v3/api-docs/**,/actuator/health,/verify/account}")
    private String[] skipPatterns;

    // Rate limiting and security settings
    @Value("${jwt.filter.max-failures-per-ip:10}")
    private int maxFailuresPerIp;

    @Value("${jwt.filter.log-all-requests:false}")
    private boolean logAllRequests;

    public JwtAuthorizationFilter(@Lazy JWTUtil jwtUtil,
                                  @Lazy UserDetailsService userDetailsService,
                                  ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        System.out.println("the path ==>" +path);

        // Skip JWT validation for public endpoints
        if (path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/api/v2/users/verify/account") ||
                path.startsWith("/favicon.ico") ||
                path.startsWith("/error") ||
                path.equals("/login") ||
                path.equals("/refreshToken") ||
                path.equals("/CHECK") ||
                path.startsWith("/api/v2/users/register")) {
            System.out.println("true the path should be skiped");
            chain.doFilter(request, response);
            return;
        }

        String requestURI = request.getRequestURI();
        String clientIP = getClientIP(request);
        String userAgent = request.getHeader("User-Agent");

        // Log request if configured
        if (logAllRequests) {
            log.debug("Processing request: {} {} from IP: {}",
                    request.getMethod(), requestURI, clientIP);
        }

        // Skip filter for configured patterns
        if (shouldSkipFilter(requestURI)) {
            log.debug("Skipping JWT filter for path: {}", requestURI);
            chain.doFilter(request, response);
            return;
        }

        try {
            // Process JWT authentication
            processJWTAuthentication(request);

            // Continue filter chain if authentication successful
            chain.doFilter(request, response);

        } catch (JwtTokenMissingException e) {
            handleMissingTokenError(request, response, e);
        } catch (JwtTokenExpiredException e) {
            handleExpiredTokenError(request, response, e);
        } catch (JwtTokenInvalidSignatureException e) {
            handleInvalidSignatureError(request, response, e);
        } catch (JwtTokenMalformedException e) {
            handleMalformedTokenError(request, response, e);
        } catch (JwtTokenUnsupportedException e) {
            handleUnsupportedTokenError(request, response, e);
        } catch (JwtTokenInvalidException e) {
            handleInvalidTokenError(request, response, e);
        } catch (UsernameNotFoundException e) {
            handleUserNotFoundError(request, response, e);
        } catch (SecurityException e) {
            handleSecurityError(request, response, e);
        } catch (IllegalArgumentException e) {
            handleIllegalArgumentError(request, response, e);
        } catch (JwtTokenException e) {
            handleGenericJwtError(request, response, e);
        } catch (Exception e) {
            handleUnexpectedError(request, response, e);
        }
    }

    /**
     * Process JWT authentication from request
     */
    private void processJWTAuthentication(HttpServletRequest request) {
        String authHeader = request.getHeader(JWTUtil.HEADER_STRING);

        // Validate and extract claims from token
        Claims claims = jwtUtil.validateTokenFromHeader(authHeader);

        if (claims == null) {
            throw new JwtTokenInvalidException("Token validation returned null claims");
        }

        // Extract user information from claims
        String email = claims.getSubject();
        if (!StringUtils.hasText(email)) {
            throw new JwtTokenInvalidException("Token subject (email) is missing or empty");
        }

        // Validate token type for access tokens
        if (!jwtUtil.isTokenOfType(jwtUtil.extractTokenFromHeader(authHeader), JWTUtil.ACCESS_TOKEN_TYPE)) {
            throw new JwtTokenInvalidException("Invalid token type. Access token required");
        }

        // Extract and validate roles
        List<String> roles = extractRolesFromClaims(claims);
        List<GrantedAuthority> authorities = convertRolesToAuthorities(roles);

        // Load user details and validate user status
        UserDetails userDetails = loadAndValidateUser(email);

        // Create and set authentication
        ApiAuthentication authentication = ApiAuthentication.authenticated(userDetails, authorities);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        // Additional security checks
        performAdditionalSecurityChecks(request, userDetails, claims);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        log.debug("Successfully authenticated user: {} with roles: {}", email, roles);
    }

    /**
     * Extract roles from JWT claims with validation
     */
    @SuppressWarnings("unchecked")
    private List<String> extractRolesFromClaims(Claims claims) {
        try {
            Object rolesObject = claims.get(JWTUtil.ROLES_CLAIM);
            if (rolesObject == null) {
                log.warn("No roles claim found in token for user: {}", claims.getSubject());
                return List.of();
            }

            if (rolesObject instanceof List) {
                List<String> roles = (List<String>) rolesObject;
                // Validate roles format
                for (String role : roles) {
                    if (!StringUtils.hasText(role)) {
                        throw new JwtTokenInvalidException("Invalid role format in token");
                    }
                }
                return roles;
            } else {
                throw new JwtTokenInvalidException("Roles claim must be a list");
            }
        } catch (ClassCastException e) {
            throw new JwtTokenInvalidException("Invalid roles format in token", e);
        }
    }

    /**
     * Convert roles to Spring Security authorities
     */
    private List<GrantedAuthority> convertRolesToAuthorities(List<String> roles) {
        return roles.stream()
                .map(role -> {
                    // Add ROLE_ prefix if not present
                    String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;
                    return new SimpleGrantedAuthority(authority);
                })
                .collect(Collectors.toList());
    }

    /**
     * Load user details and perform additional validations
     */
    private UserDetails loadAndValidateUser(String email) {
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (userDetails == null) {
                throw new UsernameNotFoundException("User details not found for: " + email);
            }

            // Check if account is enabled
            if (!userDetails.isEnabled()) {
                throw new SecurityException("User account is disabled: " + email);
            }

            // Check if account is not locked
            if (!userDetails.isAccountNonLocked()) {
                throw new SecurityException("User account is locked: " + email);
            }

            // Check if account is not expired
            if (!userDetails.isAccountNonExpired()) {
                throw new SecurityException("User account is expired: " + email);
            }

            // Check if credentials are not expired
            if (!userDetails.isCredentialsNonExpired()) {
                throw new SecurityException("User credentials are expired: " + email);
            }

            return userDetails;

        } catch (UsernameNotFoundException e) {
            log.warn("User not found during JWT authentication: {}", email);
            throw e;
        } catch (Exception e) {
            log.error("Error loading user details for: {}", email, e);
            throw new SecurityException("Error loading user details", e);
        }
    }

    /**
     * Perform additional security checks
     */
    private void performAdditionalSecurityChecks(HttpServletRequest request,
                                                 UserDetails userDetails,
                                                 Claims claims) {
        // Check token remaining time
        String token = jwtUtil.extractTokenFromHeader(request.getHeader(JWTUtil.HEADER_STRING));
        long remainingTime = jwtUtil.getRemainingExpirationTime(token);

        if (remainingTime < 0) {
            throw new JwtTokenExpiredException("Token has expired");
        }

        // Log security event for monitoring
        log.debug("Security check passed for user: {} from IP: {}, remaining token time: {}s",
                userDetails.getUsername(), getClientIP(request), remainingTime);
    }

    /**
     * Check if request should skip JWT filter
     */
    private boolean shouldSkipFilter(String requestURI) {
        return Arrays.stream(skipPatterns)
                .anyMatch(pattern -> pathMatcher.match(pattern, requestURI));
    }

    /**
     * Get client IP address including proxy headers
     */
    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    // Error handling methods

    private void handleMissingTokenError(HttpServletRequest request, HttpServletResponse response,
                                         JwtTokenMissingException e) throws IOException {
        log.warn("Missing JWT token for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request));

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Missing Authentication",
                "Authentication token is required",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.UNAUTHORIZED);
    }

    private void handleExpiredTokenError(HttpServletRequest request, HttpServletResponse response,
                                         JwtTokenExpiredException e) throws IOException {
        log.warn("Expired JWT token for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request));

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Token Expired",
                "Authentication token has expired",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.UNAUTHORIZED);
    }

    private void handleInvalidSignatureError(HttpServletRequest request, HttpServletResponse response,
                                             JwtTokenInvalidSignatureException e) throws IOException {
        log.error("Invalid JWT signature for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request));

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid Token",
                "Authentication token signature is invalid",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.UNAUTHORIZED);
    }

    private void handleMalformedTokenError(HttpServletRequest request, HttpServletResponse response,
                                           JwtTokenMalformedException e) throws IOException {
        log.warn("Malformed JWT token for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request));

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Malformed Token",
                "Authentication token format is invalid",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.BAD_REQUEST);
    }

    private void handleUnsupportedTokenError(HttpServletRequest request, HttpServletResponse response,
                                             JwtTokenUnsupportedException e) throws IOException {
        log.warn("Unsupported JWT token for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request));

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Unsupported Token",
                "Authentication token format is not supported",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.BAD_REQUEST);
    }

    private void handleInvalidTokenError(HttpServletRequest request, HttpServletResponse response,
                                         JwtTokenInvalidException e) throws IOException {
        log.warn("Invalid JWT token for request: {} from IP: {}: {}",
                request.getRequestURI(), getClientIP(request), e.getMessage());

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid Token",
                "Authentication token is invalid",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.UNAUTHORIZED);
    }

    private void handleUserNotFoundError(HttpServletRequest request, HttpServletResponse response,
                                         UsernameNotFoundException e) throws IOException {
        log.warn("User not found during JWT authentication for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request));

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "User Not Found",
                "User account not found",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.UNAUTHORIZED);
    }

    private void handleSecurityError(HttpServletRequest request, HttpServletResponse response,
                                     SecurityException e) throws IOException {
        log.error("Security error for request: {} from IP: {}: {}",
                request.getRequestURI(), getClientIP(request), e.getMessage());

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.FORBIDDEN,
                "Security Error",
                "Account access is restricted",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.FORBIDDEN);
    }

    private void handleIllegalArgumentError(HttpServletRequest request, HttpServletResponse response,
                                            IllegalArgumentException e) throws IOException {
        log.warn("Illegal argument error for request: {} from IP: {}: {}",
                request.getRequestURI(), getClientIP(request), e.getMessage());

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid Request",
                "Request contains invalid parameters",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.BAD_REQUEST);
    }

    private void handleGenericJwtError(HttpServletRequest request, HttpServletResponse response,
                                       JwtTokenException e) throws IOException {
        log.error("JWT processing error for request: {} from IP: {}: {}",
                request.getRequestURI(), getClientIP(request), e.getMessage());

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Authentication Error",
                "Authentication token processing failed",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.UNAUTHORIZED);
    }

    private void handleUnexpectedError(HttpServletRequest request, HttpServletResponse response,
                                       Exception e) throws IOException {
        log.error("Unexpected error in JWT filter for request: {} from IP: {}",
                request.getRequestURI(), getClientIP(request), e);

        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "An unexpected error occurred during authentication",
                request.getRequestURI()
        );

        sendErrorResponse(response, errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Create standardized error response
     */
    private ErrorResponse createErrorResponse(HttpStatus status, String error, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(error)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Send error response as JSON
     */
    private void sendErrorResponse(HttpServletResponse response, ErrorResponse errorResponse,
                                   HttpStatus status) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Add security headers
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    /**
     * Error response DTO
     */
    private static class ErrorResponse {
        private Instant timestamp;
        private int status;
        private String error;
        private String message;
        private String path;

        public static ErrorResponseBuilder builder() {
            return new ErrorResponseBuilder();
        }

        // Getters and setters
        public Instant getTimestamp() { return timestamp; }
        public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

        public int getStatus() { return status; }
        public void setStatus(int status) { this.status = status; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }

        public static class ErrorResponseBuilder {
            private ErrorResponse errorResponse = new ErrorResponse();

            public ErrorResponseBuilder timestamp(Instant timestamp) {
                errorResponse.setTimestamp(timestamp);
                return this;
            }

            public ErrorResponseBuilder status(int status) {
                errorResponse.setStatus(status);
                return this;
            }

            public ErrorResponseBuilder error(String error) {
                errorResponse.setError(error);
                return this;
            }

            public ErrorResponseBuilder message(String message) {
                errorResponse.setMessage(message);
                return this;
            }

            public ErrorResponseBuilder path(String path) {
                errorResponse.setPath(path);
                return this;
            }

            public ErrorResponse build() {
                return errorResponse;
            }
        }
    }
}