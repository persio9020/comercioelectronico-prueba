package co.com.comercioelectronico.aplicacion.usuario.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FiltroUsuariosTest {
    @Test void creaFiltroValido() {
        FiltroUsuarios filtro = new FiltroUsuarios("ana", "ACTIVO", 0, 20);
        assertEquals("ana", filtro.texto());
        assertEquals("ACTIVO", filtro.codigoEstado());
        assertEquals(0, filtro.pagina());
        assertEquals(20, filtro.tamano());
    }
    @Test void rechazaPaginaNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new FiltroUsuarios(null, null, -1, 10));
    }
    @Test void rechazaTamanoCero() {
        assertThrows(IllegalArgumentException.class, () -> new FiltroUsuarios(null, null, 0, 0));
    }
}
