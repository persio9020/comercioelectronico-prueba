package co.com.comercioelectronico.aplicacion.usuario.mapeador;

import co.com.comercioelectronico.aplicacion.soporte.SoportePruebas;
import co.com.comercioelectronico.aplicacion.usuario.modelo.UsuarioResumen;
import co.com.comercioelectronico.dominio.modelo.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MapeadorUsuarioTest {
    @Test void convierteUsuarioIncluyendoEstadoYRoles() {
        Usuario usuario = SoportePruebas.usuario(7L, "ana@correo.com", "ACTIVO",
                List.of(SoportePruebas.rol("CLIENTE")), "hash");
        UsuarioResumen resultado = MapeadorUsuario.aResumen(usuario);
        assertEquals(7L, resultado.id());
        assertEquals("ana@correo.com", resultado.correoElectronico());
        assertEquals("ACTIVO", resultado.codigoEstado());
        assertEquals(List.of("CLIENTE"), resultado.roles());
    }

    @Test void permiteUsuarioSinEstadoNiRoles() {
        Usuario usuario = Usuario.builder().id(8L).nombre("Luis").apellido("Díaz")
                .correoElectronico("luis@correo.com").roles(null).estado(null).build();
        UsuarioResumen resultado = MapeadorUsuario.aResumen(usuario);
        assertNull(resultado.codigoEstado());
        assertEquals(List.of(), resultado.roles());
    }
}
