package com.mjav.rubberband.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http.csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(
                                                                "/api/health",
                                                                "/api/auth/login",
                                                                "/api/users/sample-admin",
                                                                "/api/customers/sample",
                                                                "/api/products",
                                                                "/api/products/**")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/enquiries")
                                                .permitAll()
                                                .requestMatchers("/api/enquiries/**")
                                                .hasAnyRole("ADMIN", "STAFF")
                                                .requestMatchers("/api/admin/**")
                                                .hasAnyRole("ADMIN", "STAFF")
                                                .requestMatchers(
                                                                "/api/customers/me",
                                                                "/api/customers/me/enquiries",
                                                                "/api/customers/me/quotations",
                                                                "/api/customers/me/quotations/**",
                                                                "/api/customers/me/orders",
                                                                "/api/customers/me/invoices",
                                                                "/api/customers/me/invoices/**",
                                                                "/api/customers/me/messages")
                                                .hasRole("CUSTOMER")
                                                .anyRequest().authenticated())
                                .formLogin(form -> form.disable())
                                .httpBasic(httpBasic -> httpBasic.disable());

                http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}
