package com.scrum.srumapp.user.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.shared.infrastructure.security.ProjectMethodSecurityExpressionHandler;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ProjectMemberRepositoryPort projectMemberRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.projectMemberRepositoryPort = projectMemberRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable()) // Disable form login to prevent redirect to /login
                .httpBasic(basic -> basic.disable()) // Disable basic auth
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Swagger/OpenAPI documentation - all paths
                        .requestMatchers("/swagger-ui.html").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/swagger-ui/index.html").permitAll()
                        .requestMatchers("/api-docs").permitAll()
                        .requestMatchers("/api-docs/**").permitAll()
                        .requestMatchers("/v3/api-docs").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/swagger-resources/**").permitAll()
                        .requestMatchers("/webjars/**").permitAll()
                        // Public GET endpoints
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/projects").permitAll() // List all projects - public
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
        return new ProjectMethodSecurityExpressionHandler(projectMemberRepositoryPort, userRepositoryPort);
    }
}
