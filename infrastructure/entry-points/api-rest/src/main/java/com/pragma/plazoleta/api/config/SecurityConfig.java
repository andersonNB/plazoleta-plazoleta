package com.pragma.plazoleta.api.config;

import com.pragma.plazoleta.model.constants.RoleNames;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/**", "/swagger-ui/**", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/restaurantes").hasRole(RoleNames.ADMINISTRADOR)
                        .requestMatchers(HttpMethod.POST, "/api/platos").hasRole(RoleNames.PROPIETARIO)
                        .requestMatchers(HttpMethod.PATCH, "/api/platos/**").hasRole(RoleNames.PROPIETARIO)
                        .requestMatchers(HttpMethod.POST, "/api/restaurantes/*/empleados").hasRole(RoleNames.PROPIETARIO)
                        .requestMatchers(HttpMethod.GET, "/api/restaurantes").hasRole(RoleNames.CLIENTE)
                        .requestMatchers(HttpMethod.GET, "/api/restaurantes/*/platos").hasRole(RoleNames.CLIENTE)
                        .requestMatchers(HttpMethod.GET, "/api/restaurantes/*/eficiencia").hasRole(RoleNames.PROPIETARIO)
                        .requestMatchers(HttpMethod.POST, "/api/pedidos").hasRole(RoleNames.CLIENTE)
                        .requestMatchers(HttpMethod.GET, "/api/pedidos").hasRole(RoleNames.EMPLEADO)
                        .requestMatchers(HttpMethod.PATCH, "/api/pedidos/*/asignar").hasRole(RoleNames.EMPLEADO)
                        .requestMatchers(HttpMethod.PATCH, "/api/pedidos/*/listo").hasRole(RoleNames.EMPLEADO)
                        .requestMatchers(HttpMethod.PATCH, "/api/pedidos/*/entregar").hasRole(RoleNames.EMPLEADO)
                        .requestMatchers(HttpMethod.PATCH, "/api/pedidos/*/cancelar").hasRole(RoleNames.CLIENTE)
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }
}