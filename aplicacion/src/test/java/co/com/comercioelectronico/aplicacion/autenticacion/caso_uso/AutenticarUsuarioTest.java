package co.com.comercioelectronico.aplicacion.autenticacion.caso_uso;

import co.com.comercioelectronico.aplicacion.autenticacion.modelo.CredencialesAcceso;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas.*;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AutenticarUsuarioTest {
    private UsuariosMemoria usuarios;
    private CodificadorFalso codificador;
    private TokenFalso tokens;
    private AuditoriaFalsa auditoria;
    private AutenticarUsuario casoUso;

    @BeforeEach void preparar() {
        usuarios = new UsuariosMemoria();
        codificador = new CodificadorFalso();
        tokens = new TokenFalso();
        auditoria = new AuditoriaFalsa();
        usuarios.guardar(SoportePruebas.usuario(10L, "ana@correo.com", "ACTIVO",
                List.of(SoportePruebas.rol("CLIENTE")), "HASH-Clave123"));
        casoUso = new AutenticarUsuario(usuarios, codificador, tokens, auditoria);
    }

    @Test void autenticaYGeneraToken() {
        var sesion = casoUso.ejecutar(new CredencialesAcceso(" ANA@CORREO.COM ", "Clave123"));
        assertEquals(10L, sesion.usuarioId());
        assertEquals("token-prueba", sesion.token());
        assertEquals(List.of("CLIENTE"), sesion.roles());
        assertEquals(1, tokens.cantidad);
        assertEquals("INICIO_SESION", auditoria.ultimaAccion);
    }
    @Test void rechazaCredencialesNulas() {
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(null));
    }
    @Test void rechazaCorreoVacio() {
        CredencialesAcceso credenciales = new CredencialesAcceso(" ", "Clave123");
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(credenciales));
    }
    @Test void rechazaUsuarioInexistente() {
        CredencialesAcceso credenciales = new CredencialesAcceso("otro@correo.com", "Clave123");
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(credenciales));
    }
    @Test void rechazaContrasenaIncorrecta() {
        CredencialesAcceso credenciales = new CredencialesAcceso("ana@correo.com", "Incorrecta123");
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(credenciales));
    }
    @Test void rechazaUsuarioInactivo() {
        Usuario inactivo = SoportePruebas.usuario(11L, "inactivo@correo.com", "INACTIVO",
                List.of(SoportePruebas.rol("CLIENTE")), "HASH-Clave123");
        usuarios.guardar(inactivo);
        CredencialesAcceso credenciales = new CredencialesAcceso("inactivo@correo.com", "Clave123");
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(credenciales));
    }
    @Test void noGeneraTokenCuandoFallaAutenticacion() {
        CredencialesAcceso credenciales = new CredencialesAcceso("ana@correo.com", "incorrecta");
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(credenciales));
        assertEquals(0, tokens.cantidad);
        assertEquals(0, auditoria.cantidad);
    }
}
