package com.productinventory.config;

import com.productinventory.security.CustomAccessDeniedHandler;
import com.productinventory.security.JwtAuthenticationEntryPoint;
import com.productinventory.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint,
            CustomAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth

                // Login + Swagger
                .requestMatchers(
                    "/api/auth",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()

                // Doc + search: admin, manager, analyst
                .requestMatchers(HttpMethod.GET,
                        "/api/products", "/api/products/**",
                        "/api/statistics", "/api/categories")
                    .hasAnyRole("ADMIN", "MANAGER", "ANALYST")

                // Them + sua: admin, manager
                .requestMatchers(HttpMethod.POST, "/api/products/**", "/api/products")
                    .hasAnyRole("ADMIN", "MANAGER")

                .requestMatchers(HttpMethod.PUT, "/api/products/**")
                    .hasAnyRole("ADMIN", "MANAGER")

                // Xoa: chi admin
                .requestMatchers(HttpMethod.DELETE, "/api/products/**")
                    .hasRole("ADMIN")

                // Cac API khac can dang nhap
                .requestMatchers("/api/**").authenticated()

                .anyRequest().permitAll()
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
