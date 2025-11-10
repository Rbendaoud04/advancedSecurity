package com.rbd.advancedsecurity.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rbd.advancedsecurity.enumeration.LoginType;
import com.rbd.advancedsecurity.security.ApiAuthentication;
import com.rbd.advancedsecurity.security.jwt.JWTUtil;
import com.rbd.advancedsecurity.services.userDetails.CustomUserDetails;
import com.rbd.advancedsecurity.services.userService.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JWTUtil  jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    public JwtAuthenticationFilter(AuthenticationManager authenticationManager,
                                   UserService userService,JWTUtil  jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtUtil = jwtUtil;

        // You MUST call this for Spring Security to use it
        setAuthenticationManager(authenticationManager);
    }



    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        try {
            Map<String, String> credentials = new ObjectMapper().readValue(request.getInputStream(), Map.class);
            String email = credentials.get("email");
            String password = credentials.get("password");

            logger.info("Tentative d'authentification pour l'utilisateur : {}", email);
            userService.updateLoginAttempt(email, LoginType.LOGIN_ATTEMPT);

//            UsernamePasswordAuthenticationToken token =
//                    new UsernamePasswordAuthenticationToken(email, credentials.get("password"));

            ApiAuthentication token = ApiAuthentication.unauthenticated(email,password);

            return getAuthenticationManager().authenticate(token);

        } catch (IOException e) {
            logger.error("Erreur lors de la lecture des identifiants JSON : {}", e.getMessage());
            throw new RuntimeException("Échec de lecture des identifiants", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain, Authentication authResult)
            throws IOException, ServletException {

        CustomUserDetails userDetails = (CustomUserDetails) authResult.getPrincipal();
        String email = userDetails.getUsername();
        userService.updateLoginAttempt(email, LoginType.LOGIN_SUCCESS);

        logger.info("Authentification réussie pour l'utilisateur : {}", email);

        String jwtToken = jwtUtil.generateAccessToken(
                email,
                userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList())
        );

        String jwtRefreshToken = jwtUtil.generateRefreshToken(email);

        Map<String, String> tokenResponse = new HashMap<>();
        tokenResponse.put("access-token", jwtToken);
        tokenResponse.put("refresh-token", jwtRefreshToken);

        response.setContentType("application/json");
        new ObjectMapper().writeValue(response.getOutputStream(), tokenResponse);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
                                              HttpServletResponse response,
                                              AuthenticationException failed)
            throws IOException, ServletException {
        logger.warn("Échec d'authentification : {}", failed.getMessage());
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication Failed");
    }
}
