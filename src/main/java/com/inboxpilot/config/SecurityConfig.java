package com.inboxpilot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/error").permitAll()
                        .anyRequest().authenticated())
            .oauth2Login(login -> login
                        .loginPage("/")
                        .defaultSuccessUrl("/dashboard.html", true))
            .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }
}
