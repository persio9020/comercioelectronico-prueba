package co.com.comercioelectronico.infraestructura.seguridad;

import co.com.comercioelectronico.infraestructura.persistencia.adaptador.EstadoUsuarioR2dbcAdapter;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;

/**
 * Valida la firma y vigencia del JWT y comprueba en cada petición que
 * el usuario siga activo en la base de datos. Así se revoca de forma
 * efectiva el acceso de usuarios desactivados aunque conserven un JWT vigente.
 */
@Component
public class JwtAuthenticationWebFilter implements WebFilter {

    private final SecretKey key;
    private final EstadoUsuarioR2dbcAdapter estadoUsuarioAdapter;

    public JwtAuthenticationWebFilter(
            JwtProperties properties,
            EstadoUsuarioR2dbcAdapter estadoUsuarioAdapter) {
        byte[] secret = properties.secret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalArgumentException("La clave JWT debe tener al menos 32 bytes.");
        }
        this.key = Keys.hmacShaKeyFor(secret);
        this.estadoUsuarioAdapter = estadoUsuarioAdapter;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return chain.filter(exchange);
        }

        String token = header.substring(7).trim();
        return Mono.fromCallable(() -> extraerClaims(token))
                .flatMap(claims -> {
                    Long usuarioId = Long.valueOf(claims.getSubject());
                    return estadoUsuarioAdapter.estaActivo(usuarioId)
                            .flatMap(activo -> {
                                if (!Boolean.TRUE.equals(activo)) {
                                    return responderNoAutorizado(exchange);
                                }
                                UsernamePasswordAuthenticationToken authentication =
                                        construirAutenticacion(usuarioId, token, claims);
                                return chain.filter(exchange)
                                        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
                            });
                })
                .onErrorResume(error -> responderNoAutorizado(exchange));
    }

    private Claims extraerClaims(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }

    private UsernamePasswordAuthenticationToken construirAutenticacion(
            Long usuarioId, String token, Claims claims) {
        Object claimRoles = claims.get("roles");
        Collection<?> roles = claimRoles instanceof Collection<?> c ? c : List.of();

        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(Object::toString)
                .map(rol -> rol.startsWith("ROLE_") ? rol : "ROLE_" + rol)
                .map(SimpleGrantedAuthority::new)
                .toList();

        return new UsernamePasswordAuthenticationToken(usuarioId, token, authorities);
    }

    private Mono<Void> responderNoAutorizado(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        return exchange.getResponse().setComplete();
    }
}
