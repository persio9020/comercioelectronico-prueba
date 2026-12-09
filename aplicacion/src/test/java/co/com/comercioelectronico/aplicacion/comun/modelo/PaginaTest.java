package co.com.comercioelectronico.aplicacion.comun.modelo;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PaginaTest {
    @Test void creaPaginaValida() {
        Pagina<String> pagina = new Pagina<>(List.of("A", "B"), 0, 10, 2);
        assertEquals(2, pagina.contenido().size());
        assertEquals(0, pagina.pagina());
        assertEquals(10, pagina.tamano());
        assertEquals(2, pagina.totalElementos());
    }
    @Test void rechazaPaginaNegativa() {
        List<String> contenido = List.of();
        assertThrows(IllegalArgumentException.class, () -> new Pagina<>(contenido, -1, 10, 0));
    }
    @Test void rechazaTamanoCero() {
        List<String> contenido = List.of();
        assertThrows(IllegalArgumentException.class, () -> new Pagina<>(contenido, 0, 0, 0));
    }
    @Test void rechazaTotalNegativo() {
        List<String> contenido = List.of();
        assertThrows(IllegalArgumentException.class, () -> new Pagina<>(contenido, 0, 10, -1));
    }
    @Test void contenidoEsInmutable() {
        Pagina<String> pagina = new Pagina<>(List.of("A"), 0, 10, 1);
        List<String> contenido = pagina.contenido();
        assertThrows(UnsupportedOperationException.class, () -> contenido.add("B"));
    }
}
