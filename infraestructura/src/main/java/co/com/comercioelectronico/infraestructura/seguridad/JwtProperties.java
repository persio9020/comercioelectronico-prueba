package co.com.comercioelectronico.infraestructura.seguridad;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "seguridad.jwt")
public record JwtProperties(String secret, long expirationMillis) {
}
