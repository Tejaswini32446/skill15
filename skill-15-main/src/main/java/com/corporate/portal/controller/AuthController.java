package com.corporate.portal.controller;

import com.corporate.portal.config.Dtos.ApiResponse;
import com.corporate.portal.config.Dtos.LoginRequest;
import com.corporate.portal.config.Dtos.LoginResponse;
import com.corporate.portal.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Task 2: Authentication Controller
 *
 * Exposes the public /login endpoint.
 *
 * Flow:
 *  1. Receive username + password in request body
 *  2. Authenticate via AuthenticationManager (checks DB + BCrypt)
 *  3. Generate JWT token via JwtUtil
 *  4. Return token to client
 *
 * The client must include this token in subsequent requests as:
 *   Authorization: Bearer <token>
 */
@RestController
@RequestMapping
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    /**
     * POST /login
     *
     * Authenticates a user and returns a JWT token.
     *
     * Request Body:
     * {
     *   "username": "admin",
     *   "password": "admin123"
     * }
     *
     * Success Response (200):
     * {
     *   "token": "eyJhbGci...",
     *   "username": "admin",
     *   "role": "ROLE_ADMIN",
     *   "tokenType": "Bearer",
     *   "expiresInSeconds": 86400
     * }
     *
     * Failure Response (401):
     * {
     *   "status": "error",
     *   "message": "Invalid username or password"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Authenticate credentials using Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );

            // Extract authenticated user details
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // Generate JWT token
            String token = jwtUtil.generateToken(userDetails);
            String role = userDetails.getAuthorities().iterator().next().getAuthority();

            logger.info("User '{}' logged in successfully with role '{}'",
                    userDetails.getUsername(), role);

            return ResponseEntity.ok(new LoginResponse(token, userDetails.getUsername(), role));

        } catch (BadCredentialsException e) {
            logger.warn("Failed login attempt for username: '{}'", request.username());
            return ResponseEntity
                    .status(401)
                    .body(ApiResponse.error("Invalid username or password"));
        }
    }
}
