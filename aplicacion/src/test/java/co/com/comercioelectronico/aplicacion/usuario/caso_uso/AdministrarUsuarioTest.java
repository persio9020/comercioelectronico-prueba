package co.com.comercioelectronico.aplicacion.usuario.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas.*;
import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas;
import co.com.comercioelectronico.aplicacion.usuario.modelo.*;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AdministrarUsuarioTest {
    private UsuariosMemoria usuarios;
    private RolesMemoria roles;
    private EstadosMemoria estados;
    private AuditoriaFalsa auditoria;
    private AdministrarUsuario casoUso;
    private Usuario admin;
    private Usuario cliente;

    @BeforeEach void preparar() {
        usuarios = new UsuariosMemoria();
        roles = new RolesMemoria();
        estados = new EstadosMemoria();
        auditoria = new AuditoriaFalsa();
        Rol rolAdmin = SoportePruebas.rol("ADMINISTRADOR");
        Rol rolCliente = SoportePruebas.rol("CLIENTE");
        roles.agregar(rolAdmin);
        roles.agregar(rolCliente);
        estados.agregar(SoportePruebas.estado("ACTIVO"));
        estados.agregar(SoportePruebas.estado("INACTIVO"));
        admin = SoportePruebas.usuario(1L, "admin@correo.com", "ACTIVO", List.of(rolAdmin), "hash");
        cliente = SoportePruebas.usuario(2L, "cliente@correo.com", "ACTIVO", List.of(rolCliente), "hash");
        usuarios.guardar(admin);
        usuarios.guardar(cliente);
        casoUso = new AdministrarUsuario(usuarios, roles, estados, auditoria);
    }

    @Test void clienteConsultaSuPropioPerfil() {
        assertEquals(2L, casoUso.consultarPorId(2L, 2L).id());
    }
    @Test void clienteNoConsultaPerfilAjeno() {
        assertThrows(ReglaNegocioException.class, this::consultarPerfilAjeno);
    }
    @Test void administradorListaUsuarios() {
        Pagina<UsuarioResumen> pagina = casoUso.listar(1L, new FiltroUsuarios(null, null, 0, 10));
        assertEquals(2, pagina.totalElementos());
    }
    @Test void clienteNoPuedeListarUsuarios() {
        assertThrows(ReglaNegocioException.class, this::listarComoCliente);
    }
    @Test void clienteActualizaSuPerfil() {
        UsuarioResumen actualizado = casoUso.actualizar(2L, 2L,
                new ActualizacionUsuario("Carlos", "Rojas", "carlos@correo.com"));
        assertEquals("carlos@correo.com", actualizado.correoElectronico());
        assertEquals(1, auditoria.cantidad);
    }
    @Test void clienteNoActualizaPerfilAjeno() {
        assertThrows(ReglaNegocioException.class, this::actualizarPerfilAjeno);
    }
    @Test void rechazaCorreoDuplicadoEnActualizacion() {
        assertThrows(ReglaNegocioException.class, this::actualizarConCorreoDuplicado);
    }
    @Test void administradorCambiaEstado() {
        UsuarioResumen resultado = casoUso.cambiarEstado(1L, 2L, "INACTIVO");
        assertEquals("INACTIVO", resultado.codigoEstado());
        assertEquals("CAMBIO_ESTADO", auditoria.ultimaAccion);
    }
    @Test void clienteNoPuedeCambiarEstado() {
        assertThrows(ReglaNegocioException.class, this::cambiarEstadoComoCliente);
    }
    @Test void administradorAsignaRol() {
        UsuarioResumen resultado = casoUso.asignarRol(1L, 2L, "ADMINISTRADOR");
        assertTrue(resultado.roles().contains("ADMINISTRADOR"));
        assertEquals("ASIGNACION_ROL", auditoria.ultimaAccion);
    }
    @Test void clienteNoPuedeAsignarRol() {
        assertThrows(ReglaNegocioException.class, this::asignarRolComoCliente);
    }
    @Test void usuarioConsultaSusRoles() {
        assertEquals(List.of("CLIENTE"), casoUso.consultarMisRoles(2L));
    }

    private void consultarPerfilAjeno() {
        casoUso.consultarPorId(2L, 1L);
    }

    private void listarComoCliente() {
        casoUso.listar(2L, new FiltroUsuarios(null, null, 0, 10));
    }

    private void actualizarPerfilAjeno() {
        casoUso.actualizar(2L, 1L,
                new ActualizacionUsuario("Carlos", "Rojas", "carlos@correo.com"));
    }

    private void actualizarConCorreoDuplicado() {
        casoUso.actualizar(1L, 2L,
                new ActualizacionUsuario("Carlos", "Rojas", "admin@correo.com"));
    }

    private void cambiarEstadoComoCliente() {
        casoUso.cambiarEstado(2L, 2L, "INACTIVO");
    }

    private void asignarRolComoCliente() {
        casoUso.asignarRol(2L, 2L, "ADMINISTRADOR");
    }
}
