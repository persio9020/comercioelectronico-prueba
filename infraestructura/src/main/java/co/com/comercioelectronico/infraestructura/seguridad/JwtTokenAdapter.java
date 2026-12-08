package co.com.comercioelectronico.infraestructura.seguridad;

import co.com.comercioelectronico.aplicacion.autenticacion.puerto.salida.TokenPort;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Component
public class JwtTokenAdapter implements TokenPort {
    private final JwtProperties properties;
    private final SecretKey key;

    public JwtTokenAdapter(JwtProperties properties) {
        this.properties = properties;
        byte[] bytes = properties.secret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) throw new IllegalArgumentException("SEGURIDAD_JWT_SECRET debe tener al menos 32 bytes.");
        key = Keys.hmacShaKeyFor(bytes);
    }

    public TokenGenerado generar(Long id, String correo, List<String> roles) {
        Instant now = Instant.now();
        long exp = properties.expirationMillis();
        String token = Jwts.builder().subject(id.toString()).claim("correo", correo).claim("roles", roles).issuedAt(Date.from(now)).expiration(Date.from(now.plusMillis(exp))).signWith(key).compact();
        return new TokenGenerado(token, exp / 1000);
    }
}
