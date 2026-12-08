package co.com.comercioelectronico.aplicacion.usuario.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas.*;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas;
import co.com.comercioelectronico.aplicacion.usuario.modelo.*;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegistrarUsuarioTest {
    private UsuariosMemoria usuarios;
    private RolesMemoria roles;
    private EstadosMemoria estados;
    private CodificadorFalso codificador;
    private AuditoriaFalsa auditoria;
    private RegistrarUsuario casoUso;

    @BeforeEach void preparar() {
        usuarios = new UsuariosMemoria();
        roles = new RolesMemoria();
        estados = new EstadosMemoria();
        codificador = new CodificadorFalso();
        auditoria = new AuditoriaFalsa();
        roles.agregar(SoportePruebas.rol("CLIENTE"));
        estados.agregar(SoportePruebas.estado("ACTIVO"));
        casoUso = new RegistrarUsuario(usuarios, roles, estados, codificador, auditoria);
    }

    @Test void registraClienteNormalizandoCorreoYAsignandoEstadoYRol() {
        UsuarioResumen resultado = casoUso.ejecutar(
                new RegistroUsuario(" Ana ", " Pérez ", " ANA@CORREO.COM ", "Clave123"));
        assertEquals("ana@correo.com", resultado.correoElectronico());
        assertEquals("ACTIVO", resultado.codigoEstado());
        assertEquals(java.util.List.of("CLIENTE"), resultado.roles());
        assertEquals("HASH-Clave123", usuarios.buscarPorCorreo("ana@correo.com")
                .orElseThrow().getContrasenaHash());
        assertEquals(1, auditoria.cantidad);
        assertEquals("REGISTRO", auditoria.ultimaAccion);
    }

    @Test void rechazaSolicitudNula() {
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(null));
    }
    @Test void rechazaNombreVacio() {
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario(" ", "Pérez", "a@b.com", "Clave123")));
    }
    @Test void rechazaApellidoVacio() {
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario("Ana", " ", "a@b.com", "Clave123")));
    }
    @Test void rechazaCorreoInvalido() {
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario("Ana", "Pérez", "correo-invalido", "Clave123")));
    }
    @Test void rechazaContrasenaDebil() {
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario("Ana", "Pérez", "a@b.com", "1234567")));
    }
    @Test void rechazaCorreoDuplicado() {
        usuarios.correoExisteForzado = true;
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario("Ana", "Pérez", "a@b.com", "Clave123")));
    }
    @Test void fallaSiNoExisteEstadoActivo() {
        estados.datos.clear();
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario("Ana", "Pérez", "a@b.com", "Clave123")));
    }
    @Test void fallaSiNoExisteRolCliente() {
        roles.datos.clear();
        assertThrows(ReglaNegocioException.class, () -> casoUso.ejecutar(
                new RegistroUsuario("Ana", "Pérez", "a@b.com", "Clave123")));
    }
}
