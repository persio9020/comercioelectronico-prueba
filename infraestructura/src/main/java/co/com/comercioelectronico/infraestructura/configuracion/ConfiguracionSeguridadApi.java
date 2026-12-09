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
    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final String RUTA_PRODUCTOS = "/api/v1/productos/**";
    @Bean
    SecurityWebFilterChain seguridadWebFilterChain(ServerHttpSecurity http, JwtAuthenticationWebFilter jwtFilter) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable).httpBasic(ServerHttpSecurity.HttpBasicSpec::disable).formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(e -> e
                        .pathMatchers("/api/v1/auth/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/usuarios").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/productos", RUTA_PRODUCTOS).permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/categorias", "/api/v1/marcas").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/productos/*/inventario").permitAll()
                        .pathMatchers(HttpMethod.POST, RUTA_PRODUCTOS).hasRole(ROL_ADMINISTRADOR)
                        .pathMatchers(HttpMethod.PUT, RUTA_PRODUCTOS).hasRole(ROL_ADMINISTRADOR)
                        .pathMatchers(HttpMethod.DELETE, RUTA_PRODUCTOS).hasRole(ROL_ADMINISTRADOR)
                        .pathMatchers("/api/v1/reportes/**").hasRole(ROL_ADMINISTRADOR)
                        .pathMatchers(HttpMethod.GET, "/api/v1/usuarios").hasRole(ROL_ADMINISTRADOR)
                        .pathMatchers(HttpMethod.PATCH, "/api/v1/usuarios/*/estado", "/api/v1/usuarios/*/roles").hasRole(ROL_ADMINISTRADOR)
                        .pathMatchers("/api/v1/usuarios/**").authenticated()
                        .pathMatchers("/api/v1/productos/*/inventario/**").hasRole(ROL_ADMINISTRADOR)
                        .anyExchange().authenticated()).addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION).build();
    }
}
