package co.com.comercioelectronico.aplicacion.usuario.modelo;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioResumenTest {
    @Test void reemplazaRolesNulosPorListaVacia() {
        UsuarioResumen resumen = new UsuarioResumen(1L, "Ana", "Pérez", "a@b.com",
                "ACTIVO", null, null);
        assertEquals(List.of(), resumen.roles());
    }
    @Test void copiaListaDeRolesParaEvitarMutacionesExternas() {
        var roles = new ArrayList<>(List.of("CLIENTE"));
        UsuarioResumen resumen = new UsuarioResumen(1L, "Ana", "Pérez", "a@b.com",
                "ACTIVO", roles, null);
        roles.add("ADMINISTRADOR");
        assertEquals(List.of("CLIENTE"), resumen.roles());
        List<String> rolesInmutables = resumen.roles();
        assertThrows(UnsupportedOperationException.class, () -> rolesInmutables.add("OTRO"));
    }
}
