package com.narendra.apigateway.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                // Disable CSRF for stateless API
                .csrf(csrf -> csrf.disable())
                // Set session management to stateless, as is typical for APIs
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Configure authorization rules for HTTP requests
                .authorizeHttpRequests(auth -> auth
                        // Allow all requests to public endpoints
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers(HttpMethod.PUT,"/api/admin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/admin/**").hasAnyRole("SUPER_ADMIN","ADMIN")
                        // Authenticate any other request
                        .anyRequest().authenticated()
                )
                // Enable HTTP Basic authentication with default settings
                .httpBasic(Customizer.withDefaults());
        return httpSecurity.build();
    }

    // Bean for a password encoder, using BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Bean to set up an in-memory user manager with the configured admin user
    @Bean
    public InMemoryUserDetailsManager inMemoryUserDetailsManager() {
        // Create an admin user with the values injected from the properties file
        // and encode the password using the BCryptPasswordEncoder bean
        UserDetails adminUser = User.withUsername(adminUsername)
                .password(passwordEncoder().encode(adminPassword))
                .roles("ADMIN")
                .build();
        UserDetails superUser = User.withUsername("super"+adminUsername)
                .password(passwordEncoder().encode("super"+adminPassword))
                .roles("SUPER_ADMIN")
                .build();

        return new InMemoryUserDetailsManager(adminUser,superUser);
    }
}
