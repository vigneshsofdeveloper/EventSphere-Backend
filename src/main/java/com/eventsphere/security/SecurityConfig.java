
package com.eventsphere.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // AUTHENTICATION PROVIDER
    // ==========================================

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // ==========================================
    // AUTHENTICATION MANAGER
    // ==========================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    // ==========================================
    // CORS CONFIGURATION
    // ==========================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Allowed frontend origins
        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:5173",
                        "https://eventsphere-frontend-tan.vercel.app"
                )
        );

        // Allowed HTTP methods
        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "PATCH",
                        "OPTIONS"
                )
        );

        // Allow request headers, including Authorization
        configuration.setAllowedHeaders(
                List.of("*")
        );

        // Allow JWT Authorization headers and credentials
        configuration.setAllowCredentials(true);

        // Cache preflight response for one hour
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // ==========================================
    // SECURITY FILTER CHAIN
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // Enable CORS
            .cors(cors -> cors.configurationSource(
                    corsConfigurationSource()
            ))

            // Disable CSRF for stateless JWT authentication
            .csrf(csrf -> csrf.disable())

            // Stateless session management
            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            // Authentication provider
            .authenticationProvider(authenticationProvider())

            // Exception handling
            .exceptionHandling(exception -> exception

                    .authenticationEntryPoint(
                            (request, response, ex) -> {
                                response.setStatus(
                                        HttpStatus.UNAUTHORIZED.value()
                                );
                            }
                    )

                    .accessDeniedHandler(
                            (request, response, ex) -> {
                                response.setStatus(
                                        HttpStatus.FORBIDDEN.value()
                                );
                            }
                    )
            )

            // Endpoint authorization
            .authorizeHttpRequests(auth -> auth

                    // Allow all CORS preflight requests
                    .requestMatchers(
                            HttpMethod.OPTIONS,
                            "/**"
                    ).permitAll()

                    // Public authentication endpoints
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/register",
                            "/api/auth/login",
                            "/api/auth/forgot-password",
                            "/api/auth/verify-reset-otp",
                            "/api/auth/reset-password"
                    ).permitAll()

                    // Public event viewing
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/events/**"
                    ).permitAll()

                    // Admin APIs
                    .requestMatchers("/api/admin/**")
                            .hasRole("ADMIN")

                    // Organizer APIs
                    .requestMatchers("/api/organizer/**")
                            .hasAnyRole("ADMIN", "ORGANIZER")

                    // Customer APIs
                    .requestMatchers("/api/customer/**")
                            .hasAnyRole("ADMIN", "CUSTOMER")

                    // Finance APIs
                    .requestMatchers("/api/finance/**")
                            .hasAnyRole("ADMIN", "ORGANIZER")

                    // Event creation
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/events/**"
                    ).hasAnyRole("ADMIN", "ORGANIZER")

                    // Event updates
                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/events/**"
                    ).hasAnyRole("ADMIN", "ORGANIZER")

                    // Event deletion
                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/events/**"
                    ).hasAnyRole("ADMIN", "ORGANIZER")

                    // Organizer booking API
                    .requestMatchers("/api/bookings/organizer")
                            .hasAnyRole("ADMIN", "ORGANIZER")

                    // Customer booking APIs
                    .requestMatchers("/api/bookings/**")
                            .hasRole("CUSTOMER")

                    // All remaining endpoints require authentication
                    .anyRequest().authenticated()
            )

            // JWT authentication filter
            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
