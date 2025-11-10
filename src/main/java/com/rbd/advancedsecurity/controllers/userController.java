package com.rbd.advancedsecurity.controllers;

import com.rbd.advancedsecurity.dto.request.UserRequestDto;
import com.rbd.advancedsecurity.dto.response.ApiResponse;
import com.rbd.advancedsecurity.dto.response.UserResponseDto;
import com.rbd.advancedsecurity.entities.RoleEntity;
import com.rbd.advancedsecurity.services.userService.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v2/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management V2", description = "Endpoints for user registration and role management")
public class userController {

    private final UserService userService;

    @Operation(summary = "Get role by name")
    @GetMapping("/roles/{name}")
    public ResponseEntity<ApiResponse> getRoleByName(@PathVariable String name, HttpServletRequest request) {
        log.info("Fetching role with name: {}", name);
        RoleEntity role = userService.getRoleName(name);
        return ResponseEntity.ok(ApiResponse.success(request.getRequestURI(),"Role retrieved successfully", Map.of("role", role)));
    }

    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody UserRequestDto request,HttpServletRequest httpRequest) {
        log.info("Registering new user with email: {}", request.getEmail());
         UserResponseDto userResponseDto = userService.createUser(request);
        return ResponseEntity.ok(ApiResponse.success(
                httpRequest.getRequestURI(),
                "User registration initiated",
                Map.of("user",userResponseDto)
        ));
    }
    @Operation(summary = "verify account of a new user")
    @GetMapping("/verify/account")
    public ResponseEntity<ApiResponse> verifyUser(@RequestParam("token") String key ,HttpServletRequest httpRequest) {
        log.info("verify account of a new user");
        userService.verifyAccountKey(key);
        return ResponseEntity.ok(ApiResponse.success(
                httpRequest.getRequestURI(),
                "Account is verified",
                Map.of("user","user")
        ));
}}
