package co.com.comercioelectronico.aplicacion.autenticacion.caso_uso;

import co.com.comercioelectronico.aplicacion.autenticacion.modelo.CredencialesAcceso;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas.*;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class AutenticarUsuarioTest {
    private UsuariosMemoria usuarios;
    private CodificadorFalso codificador;
    private TokenFalso tokens;
    private AuditoriaFalsa auditoria;
    private AutenticarUsuario casoUso;

    @BeforeEach
    void preparar() {
        usuarios = new UsuariosMemoria();
        codificador = new CodificadorFalso();
        tokens = new TokenFalso();
        auditoria = new AuditoriaFalsa();
        usuarios.guardar(SoportePruebas.usuario(10L, "ana@correo.com", "ACTIVO",
                List.of(SoportePruebas.rol("CLIENTE")), "HASH-Clave123"));
        casoUso = new AutenticarUsuario(usuarios, codificador, tokens, auditoria);
    }

    @Test
    void autenticaYGeneraToken() {
        var sesion = casoUso.ejecutar(new CredencialesAcceso(" ANA@CORREO.COM ", "Clave123"));
        assertEquals(10L, sesion.usuarioId());
        assertEquals("token-prueba", sesion.token());
        assertEquals(List.of("CLIENTE"), sesion.roles());
        assertEquals(1, tokens.cantidad);
        assertEquals("INICIO_SESION", auditoria.ultimaAccion);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("credencialesInvalidas")
    void rechazaCredencialesInvalidas(String escenario, CredencialesAcceso credenciales,
                                      boolean registrarUsuarioInactivo) {
        if (registrarUsuarioInactivo) {
            Usuario inactivo = SoportePruebas.usuario(11L, "inactivo@correo.com", "INACTIVO",
                    List.of(SoportePruebas.rol("CLIENTE")), "HASH-Clave123");
            usuarios.guardar(inactivo);
        }

        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(credenciales));
        assertEquals(0, tokens.cantidad);
        assertEquals(0, auditoria.cantidad);
    }

    private static Stream<Arguments> credencialesInvalidas() {
        return Stream.of(
                Arguments.of("rechaza credenciales nulas", null, false),
                Arguments.of("rechaza correo vacío",
                        new CredencialesAcceso(" ", "Clave123"), false),
                Arguments.of("rechaza usuario inexistente",
                        new CredencialesAcceso("otro@correo.com", "Clave123"), false),
                Arguments.of("rechaza contraseña incorrecta",
                        new CredencialesAcceso("ana@correo.com", "Incorrecta123"), false),
                Arguments.of("rechaza usuario inactivo",
                        new CredencialesAcceso("inactivo@correo.com", "Clave123"), true)
        );
    }
}
