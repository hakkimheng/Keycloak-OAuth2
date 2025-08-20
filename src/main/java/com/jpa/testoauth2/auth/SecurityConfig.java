package com.jpa.testoauth2.auth;
// SecurityConfig.java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Swagger/OpenAPI endpoints should be public
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/", "/api/public/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("admin")        // expects ROLE_admin
                        .requestMatchers("/api/read/**").hasAuthority("SCOPE_read")
                        .anyRequest().authenticated()
                )
                .oauth2Login(o -> o.defaultSuccessUrl("/me", true))          // for MVC login via mvc-app
                .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter())))
                .cors(Customizer.withDefaults())
                .logout(l -> l.logoutSuccessUrl("/"));
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthConverter() {
        var scopes = new JwtGrantedAuthoritiesConverter();
        scopes.setAuthoritiesClaimName("scope");    // Keycloak can include "scope": "profile email read"
        scopes.setAuthorityPrefix("SCOPE_");

        return new JwtAuthenticationConverter() {{
            setJwtGrantedAuthoritiesConverter(jwt -> {
                var granted = new java.util.HashSet<GrantedAuthority>(scopes.convert(jwt));
                var realmAccess = jwt.getClaimAsMap("realm_access");
                if (realmAccess != null && realmAccess.get("roles") instanceof java.util.List<?> roles) {
                    for (Object r : roles) granted.add(() -> "ROLE_" + r);
                }
                return granted;
            });
        }};
    }
}