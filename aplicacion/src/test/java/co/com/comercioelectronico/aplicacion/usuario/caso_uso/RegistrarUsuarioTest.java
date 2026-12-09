package co.com.comercioelectronico.aplicacion.usuario.caso_uso;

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
    private RegistroUsuario solicitudActual;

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
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudNula);
    }
    @Test void rechazaNombreVacio() {
        RegistroUsuario solicitud = new RegistroUsuario(" ", "Pérez", "a@b.com", "Clave123");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }
    @Test void rechazaApellidoVacio() {
        RegistroUsuario solicitud = new RegistroUsuario("Ana", " ", "a@b.com", "Clave123");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }
    @Test void rechazaCorreoInvalido() {
        RegistroUsuario solicitud = new RegistroUsuario("Ana", "Pérez", "correo-invalido", "Clave123");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }
    @Test void rechazaContrasenaDebil() {
        RegistroUsuario solicitud = new RegistroUsuario("Ana", "Pérez", "a@b.com", "1234567");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }
    @Test void rechazaCorreoDuplicado() {
        usuarios.correoExisteForzado = true;
        RegistroUsuario solicitud = new RegistroUsuario("Ana", "Pérez", "a@b.com", "Clave123");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }
    @Test void fallaSiNoExisteEstadoActivo() {
        estados.datos.clear();
        RegistroUsuario solicitud = new RegistroUsuario("Ana", "Pérez", "a@b.com", "Clave123");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }
    @Test void fallaSiNoExisteRolCliente() {
        roles.datos.clear();
        RegistroUsuario solicitud = new RegistroUsuario("Ana", "Pérez", "a@b.com", "Clave123");
        solicitudActual = solicitud;
        assertThrows(ReglaNegocioException.class, this::ejecutarSolicitudPreparada);
    }

    private void ejecutarSolicitudNula() {
        casoUso.ejecutar(null);
    }

    private void ejecutarSolicitudPreparada() {
        casoUso.ejecutar(solicitudActual);
    }
}
