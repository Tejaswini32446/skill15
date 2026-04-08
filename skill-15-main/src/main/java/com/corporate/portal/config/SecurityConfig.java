package com.corporate.portal.config;

import com.corporate.portal.filter.JwtAuthenticationFilter;
import com.corporate.portal.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Task 3: Spring Security Configuration with JWT Filter
 *
 * Configures:
 *  - Stateless session management (no HTTP sessions – JWT handles state)
 *  - Public endpoints: /login, /h2-console/**
 *  - Role-restricted endpoints:
 *      /admin/** → ADMIN role only
 *      /employee/** → EMPLOYEE role only
 *  - JWT filter wired before UsernamePasswordAuthenticationFilter
 *  - BCrypt password encoding
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          CustomUserDetailsService userDetailsService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (not needed for stateless REST APIs)
            .csrf(AbstractHttpConfigurer::disable)

            // Allow H2 console frames
            .headers(headers ->
                headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))

            // Configure endpoint access rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints – no token required
                .requestMatchers("/login").permitAll()
                .requestMatchers("/h2-console/**").permitAll()

                // Task 4: Admin-only endpoints
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Task 4: Employee endpoints
                .requestMatchers("/employee/**").hasAnyRole("EMPLOYEE", "ADMIN")

                // All other requests must be authenticated
                .anyRequest().authenticated()
            )

            // Stateless session – no HTTP sessions created
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Register custom AuthenticationProvider
            .authenticationProvider(authenticationProvider())

            // Add JWT filter BEFORE Spring's default auth filter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * DaoAuthenticationProvider wires our CustomUserDetailsService
     * with BCrypt password encoding for authentication.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * BCryptPasswordEncoder – industry standard for password hashing.
     * Default strength factor is 10.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Expose the AuthenticationManager bean for use in AuthController.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
