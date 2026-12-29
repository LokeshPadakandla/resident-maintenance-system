
package com.maintenance.resident.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

import com.maintenance.resident.repository.UserRepository;

@Configuration
public class SecurityConfig {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public SecurityConfig(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers(
                                "/users/register",
                                "/users/login"
                        ).permitAll()

                        // Swagger public access
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Resident can create complaints
                        .requestMatchers(HttpMethod.POST, "/complaints")
                        .hasAnyRole("RESIDENT", "ADMIN")

                        // Resident can upload complaint images
                        .requestMatchers(
                                HttpMethod.POST,
                                "/complaints/*/image"
                        ).hasRole("RESIDENT")

                        // Resident can view own complaints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/my-complaints"
                        ).hasRole("RESIDENT")

                        // Technician can view assigned complaints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/assigned-to-me"
                        ).hasRole("TECHNICIAN")

                        // Only Admin can view all complaints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/**"
                        ).hasRole("ADMIN")

                        // Only Admin can update complaint details
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/complaints/**"
                        ).hasRole("ADMIN")

                        // Admin and Technician can update status
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/complaints/**"
                        ).hasAnyRole("ADMIN", "TECHNICIAN")

                        // Only Admin can delete complaints
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/complaints/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtService, userRepository),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
