package com.shopping.platform.category.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // CHANGE "READ" TO "SCOPE_read"
                        .requestMatchers("/api/v1/categories/**").hasAuthority("SCOPE_read")
                        .anyRequest().denyAll()
                )
                // Note: For a real Resource Server, you usually use .oauth2ResourceServer(...)
                // instead of httpBasic, but let's keep it for your test setup for now.
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}