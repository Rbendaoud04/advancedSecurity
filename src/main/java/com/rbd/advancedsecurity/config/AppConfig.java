package com.rbd.advancedsecurity.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rbd.advancedsecurity.dto.response.ApiResponse;
import com.rbd.advancedsecurity.security.filter.JwtAuthenticationFilter;
import com.rbd.advancedsecurity.security.filter.JwtAuthorizationFilter;
import com.rbd.advancedsecurity.security.jwt.JWTUtil;
import com.rbd.advancedsecurity.services.userService.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class AppConfig {

//    private final AccountService accountService;
    private final JwtAuthorizationFilter jwtAuthorizationFilter;





    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,  JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {



        http
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for stateless authentication
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Stateless API
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/favicon.ico**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/verify/account**",
                                "/webjars/**",
                                "/login",
                                "/register",
                                "/refreshToken",
                                "/api/v2/users/verify/account**",
                                "/CHECK",
                                "/api/v2/users/register"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilter(jwtAuthenticationFilter)
                .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // ✅ Proper CORS handling
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling
                                .authenticationEntryPoint((request, response, authException) -> {
                                    // Ici tu peux créer ta réponse JSON d’erreur
                                    response.setContentType("application/json");
                                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                    ApiResponse apiResponse = ApiResponse.error(
                                            request.getRequestURI(),
                                            HttpStatus.UNAUTHORIZED,
                                            "Unauthorized: " + authException.getMessage(),
                                            authException
                                    );
                                    String json = new ObjectMapper().writeValueAsString(apiResponse);
                                    response.getWriter().write(json);
                                })
                );


        return http.build();
    }



    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(AuthenticationManager authenticationManager,
                                                           UserService userService, JWTUtil jwtUtil) {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(authenticationManager, userService,jwtUtil);
        filter.setFilterProcessesUrl("/login"); // optional
        return filter;
    }


    // ✅ Corrected CORS configuration using a Bean (Fully compatible with Spring Security 6.1+)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));  // Allow React frontend
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")); // Include OPTIONS for preflight
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);  // Required for authentication

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
