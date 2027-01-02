
package com.maintenance.resident.config;

import com.maintenance.resident.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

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
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Allow local and deployed frontend
        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:5173",
                        "https://resident-maintenance-frontend.vercel.app"
                )
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // CORS preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public endpoints
                        .requestMatchers(
                                "/hello",
                                "/users/register",
                                "/users/login"
                        ).permitAll()

                        // Swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Admin can view all users
                        .requestMatchers(
                                HttpMethod.GET,
                                "/users"
                        ).hasRole("ADMIN")

                        // Admin can view technicians
                        .requestMatchers(
                                HttpMethod.GET,
                                "/users/technicians"
                        ).hasRole("ADMIN")
                        // Admin can create technician accounts
                        .requestMatchers(
                                HttpMethod.POST,
                                "/users/technicians"
                        ).hasRole("ADMIN")

                        // Create complaint
                        .requestMatchers(HttpMethod.POST, "/complaints")
                        .hasAnyRole("RESIDENT", "ADMIN")

                        // Upload complaint image
                        .requestMatchers(
                                HttpMethod.POST,
                                "/complaints/*/image"
                        ).hasRole("RESIDENT")

                        // Resident complaint list
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/my-complaints"
                        ).hasRole("RESIDENT")

                        // Resident individual complaint details
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/my-complaints/**"
                        ).hasRole("RESIDENT")

                        // Technician assigned complaints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/assigned-to-me"
                        ).hasRole("TECHNICIAN")

                        // Admin can view all complaints
                        .requestMatchers(
                                HttpMethod.GET,
                                "/complaints/**"
                        ).hasRole("ADMIN")

                        // Admin can update complaint details
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/complaints/**"
                        ).hasRole("ADMIN")

                        // Admin and Technician can update status
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/complaints/**"
                        ).hasAnyRole("ADMIN", "TECHNICIAN")

                        // Admin can delete complaints
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/complaints/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        new JwtAuthenticationFilter(
                                jwtService,
                                userRepository
                        ),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
