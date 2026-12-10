package com.pragma.plazoleta.api;

import com.pragma.plazoleta.api.config.CorsConfig;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

// Contexto mínimo para probar SOLO la capa web (controller + advisor + filtros).
// El scaffold lo generó con el paquete de ejemplo "co.com.bancolombia.api": se corrige al nuestro.
@Configuration
@EnableAutoConfiguration
@EnableWebMvc
@ComponentScan(basePackages = "com.pragma.plazoleta.api",
        // CorsConfig necesita la propiedad cors.allowed-origins del yaml, que en este test no existe.
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = CorsConfig.class
        ))
@Import(ApiRest.class)
public class TestConfig {
}
