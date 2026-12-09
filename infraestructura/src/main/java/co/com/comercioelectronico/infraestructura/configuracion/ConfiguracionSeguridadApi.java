package co.com.comercioelectronico.infraestructura.configuracion;

import co.com.comercioelectronico.infraestructura.seguridad.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class ConfiguracionSeguridadApi {
    @Bean
    SecurityWebFilterChain seguridadWebFilterChain(ServerHttpSecurity http, JwtAuthenticationWebFilter jwtFilter) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable).httpBasic(ServerHttpSecurity.HttpBasicSpec::disable).formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(e -> e
                        .pathMatchers("/api/v1/auth/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/usuarios").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/productos", "/api/v1/productos/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/categorias", "/api/v1/marcas").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/productos/*/inventario").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/productos/**").hasRole("ADMINISTRADOR")
                        .pathMatchers(HttpMethod.PUT, "/api/v1/productos/**").hasRole("ADMINISTRADOR")
                        .pathMatchers(HttpMethod.DELETE, "/api/v1/productos/**").hasRole("ADMINISTRADOR")
                        .pathMatchers(HttpMethod.GET, "/api/v1/usuarios").hasRole("ADMINISTRADOR")
                        .pathMatchers(HttpMethod.PATCH, "/api/v1/usuarios/*/estado", "/api/v1/usuarios/*/roles").hasRole("ADMINISTRADOR")
                        .pathMatchers("/api/v1/usuarios/**").authenticated()
                        .pathMatchers("/api/v1/productos/*/inventario/**").hasRole("ADMINISTRADOR")
                        .anyExchange().authenticated()).addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION).build();
    }
}
