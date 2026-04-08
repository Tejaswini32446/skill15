package com.corporate.portal.filter;

import com.corporate.portal.security.CustomUserDetailsService;
import com.corporate.portal.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Task 3: JWT Authentication Filter
 *
 * Intercepts every incoming HTTP request (once per request via OncePerRequestFilter).
 *
 * Flow:
 *  1. Extract Bearer token from Authorization header
 *  2. Parse username from JWT
 *  3. Load UserDetails from DB
 *  4. Validate token (signature + expiry)
 *  5. Set Authentication in SecurityContext if valid
 *
 * If the token is missing or invalid, the request proceeds unauthenticated
 * and Spring Security will reject it at the secured endpoint level.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTH_HEADER = "Authorization";

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String jwt = extractJwtFromRequest(request);

            if (StringUtils.hasText(jwt)) {
                String username = jwtUtil.extractUsername(jwt);

                // Only set authentication if not already authenticated
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (jwtUtil.isTokenValid(jwt, userDetails)) {
                        // Create authentication token with granted authorities (roles)
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities()
                                );
                        authToken.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request)
                        );

                        // Authenticate the user in Spring Security context
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        logger.debug("Authenticated user '{}' with role '{}'",
                                username, userDetails.getAuthorities());
                    } else {
                        logger.warn("JWT token validation failed for user '{}'", username);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Could not authenticate user from JWT: {}", e.getMessage());
        }

        // Continue filter chain regardless (Spring Security will block if unauthorized)
        filterChain.doFilter(request, response);
    }

    /**
     * Extract the JWT string from the Authorization header.
     * Expected format: "Authorization: Bearer <token>"
     *
     * @return raw JWT string or null if not present
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
