package com.rbd.advancedsecurity.security.jwt;

import com.rbd.advancedsecurity.exception.jwtExceptions.*;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class JWTUtil {

    // Configuration properties with sensible defaults
    @Value("${jwt.secret:mySecretKey}")
    private String jwtSecret;

    @Value("${jwt.access-token.expiration:900}") // 15 minutes
    private long accessTokenExpirationInSeconds;

    @Value("${jwt.refresh-token.expiration:604800}") // 7 days
    private long refreshTokenExpirationInSeconds;

    @Value("${jwt.issuer:rbd-advanced-security}")
    private String issuer;

    // Constants
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";
    public static final String ROLES_CLAIM = "roles";
    public static final String TOKEN_TYPE_CLAIM = "token_type";
    public static final String ACCESS_TOKEN_TYPE = "access";
    public static final String REFRESH_TOKEN_TYPE = "refresh";

    /**
     * Generate a secure signing key from the configured secret
     */
    private Key getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generate JWT access token with user information and roles
     *
     * @param username The username to embed in the token
     * @param roles List of user roles
     * @return Generated JWT token
     * @throws JwtTokenException if token generation fails
     */
    public  String generateAccessToken(String username, List<String> roles) {
        validateInput(username, "Username cannot be null or empty");

        try {
            List<String> rolesList = Optional.ofNullable(roles).orElse(List.of());
            Instant now = Instant.now();

            return Jwts.builder()
                    .setSubject(username)
                    .setIssuer(issuer)
                    .setIssuedAt(Date.from(now))
                    .setExpiration(Date.from(now.plus(accessTokenExpirationInSeconds, ChronoUnit.SECONDS)))
                    .claim(ROLES_CLAIM, rolesList)
                    .claim(TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE)
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            log.error("Error generating access token for user: {}", username, e);
            throw new JwtTokenException("Failed to generate access token", e);
        }
    }

    /**
     * Generate JWT refresh token
     *
     * @param username The username to embed in the token
     * @return Generated refresh JWT token
     * @throws JwtTokenException if token generation fails
     */
    public  String generateRefreshToken(String username) {
        validateInput(username, "Username cannot be null or empty");

        try {
            Instant now = Instant.now();

            return Jwts.builder()
                    .setSubject(username)
                    .setIssuer(issuer)
                    .setIssuedAt(Date.from(now))
                    .setExpiration(Date.from(now.plus(refreshTokenExpirationInSeconds, ChronoUnit.SECONDS)))
                    .claim(TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE)
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            log.error("Error generating refresh token for user: {}", username, e);
            throw new JwtTokenException("Failed to generate refresh token", e);
        }
    }

    /**
     * Validate and parse JWT token from authorization header
     *
     * @param authHeader The authorization header value
     * @return JWT Claims if valid
     * @throws JwtTokenMissingException if header is missing or invalid format
     * @throws JwtTokenExpiredException if token is expired
     * @throws JwtTokenMalformedException if token is malformed
     * @throws JwtTokenInvalidSignatureException if signature is invalid
     * @throws JwtTokenUnsupportedException if token format is unsupported
     * @throws JwtTokenInvalidException if token is invalid for other reasons
     */
    public Claims validateTokenFromHeader(String authHeader) {
        if (!StringUtils.hasText(authHeader)) {
            throw new JwtTokenMissingException("Authorization header is missing");
        }

        if (!authHeader.startsWith(TOKEN_PREFIX)) {
            throw new JwtTokenMissingException("Authorization header must start with 'Bearer '");
        }

        String token = authHeader.substring(TOKEN_PREFIX.length());
        return validateToken(token);
    }

    /**
     * Validate and parse JWT token
     *
     * @param token The JWT token string
     * @return JWT Claims if valid
     * @throws JwtTokenExpiredException if token is expired
     * @throws JwtTokenMalformedException if token is malformed
     * @throws JwtTokenInvalidSignatureException if signature is invalid
     * @throws JwtTokenUnsupportedException if token format is unsupported
     * @throws JwtTokenInvalidException if token is invalid for other reasons
     */
    public Claims validateToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new JwtTokenInvalidException("Token cannot be null or empty");
        }

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .requireIssuer(issuer)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("JWT token expired for subject: {}", e.getClaims().getSubject());
            throw new JwtTokenExpiredException("JWT token has expired", e);
        } catch (MalformedJwtException e) {
            log.error("Malformed JWT token: {}", e.getMessage());
            throw new JwtTokenMalformedException("JWT token is malformed", e);
        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
            throw new JwtTokenInvalidSignatureException("JWT signature is invalid", e);
        } catch (UnsupportedJwtException e) {
            log.error("Unsupported JWT token: {}", e.getMessage());
            throw new JwtTokenUnsupportedException("JWT token format is unsupported", e);
        } catch (IllegalArgumentException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            throw new JwtTokenInvalidException("JWT token is invalid", e);
        } catch (Exception e) {
            log.error("Unexpected error during JWT validation: {}", e.getMessage());
            throw new JwtTokenException("Token validation failed", e);
        }
    }

    /**
     * Extract username from token
     *
     * @param token JWT token
     * @return username
     * @throws JwtTokenException if extraction fails
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getSubject();
        } catch (JwtTokenException e) {
            throw e; // Re-throw JWT specific exceptions
        } catch (Exception e) {
            log.error("Error extracting username from token", e);
            throw new JwtTokenException("Failed to extract username from token", e);
        }
    }

    /**
     * Extract roles from token
     *
     * @param token JWT token
     * @return List of roles
     * @throws JwtTokenException if extraction fails
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        try {
            Claims claims = validateToken(token);
            Object rolesClaim = claims.get(ROLES_CLAIM);
            if (rolesClaim instanceof List) {
                return (List<String>) rolesClaim;
            }
            return List.of();
        } catch (JwtTokenException e) {
            throw e; // Re-throw JWT specific exceptions
        } catch (Exception e) {
            log.error("Error extracting roles from token", e);
            throw new JwtTokenException("Failed to extract roles from token", e);
        }
    }

    /**
     * Check if token is expired without throwing exception
     *
     * @param token JWT token
     * @return true if expired, false otherwise
     */
    public boolean isTokenExpired(String token) {
        try {
            validateToken(token);
            return false;
        } catch (JwtTokenExpiredException e) {
            return true;
        } catch (JwtTokenException e) {
            // For other JWT exceptions, we consider the token as invalid/expired
            return true;
        }
    }

    /**
     * Check if token is of specific type (access or refresh)
     *
     * @param token JWT token
     * @param expectedType expected token type
     * @return true if token matches expected type
     */
    public boolean isTokenOfType(String token, String expectedType) {
        try {
            Claims claims = validateToken(token);
            String tokenType = claims.get(TOKEN_TYPE_CLAIM, String.class);
            return expectedType.equals(tokenType);
        } catch (JwtTokenException e) {
            return false;
        }
    }

    /**
     * Extract token from authorization header
     *
     * @param authHeader authorization header value
     * @return token string or null if not found
     */
    public String extractTokenFromHeader(String authHeader) {
        if (StringUtils.hasText(authHeader) && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * Get remaining time before token expires
     *
     * @param token JWT token
     * @return remaining time in seconds, -1 if expired or invalid
     */
    public long getRemainingExpirationTime(String token) {
        try {
            Claims claims = validateToken(token);
            Date expiration = claims.getExpiration();
            long remaining = expiration.getTime() - System.currentTimeMillis();
            return remaining > 0 ? remaining / 1000 : -1;
        } catch (JwtTokenException e) {
            return -1;
        }
    }

    /**
     * Validate input parameters
     *
     * @param input input to validate
     * @param errorMessage error message if validation fails
     * @throws JwtTokenInvalidException if validation fails
     */
    private void validateInput(String input, String errorMessage) {
        if (!StringUtils.hasText(input)) {
            throw new JwtTokenInvalidException(errorMessage);
        }
    }

    // Getters for configuration values (useful for testing)
    public long getAccessTokenExpirationInSeconds() {
        return accessTokenExpirationInSeconds;
    }

    public long getRefreshTokenExpirationInSeconds() {
        return refreshTokenExpirationInSeconds;
    }

    public String getIssuer() {
        return issuer;
    }
}