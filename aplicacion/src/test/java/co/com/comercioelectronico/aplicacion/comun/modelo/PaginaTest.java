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
        assertThrows(IllegalArgumentException.class, this::crearPaginaNegativa);
    }
    @Test void rechazaTamanoCero() {
        assertThrows(IllegalArgumentException.class, this::crearTamanoCero);
    }
    @Test void rechazaTotalNegativo() {
        assertThrows(IllegalArgumentException.class, this::crearTotalNegativo);
    }
    private Pagina<String> crearPaginaNegativa() {
        return new Pagina<>(List.of(), -1, 10, 0);
    }

    private Pagina<String> crearTamanoCero() {
        return new Pagina<>(List.of(), 0, 0, 0);
    }

    private Pagina<String> crearTotalNegativo() {
        return new Pagina<>(List.of(), 0, 10, -1);
    }

    @Test void contenidoEsInmutable() {
        Pagina<String> pagina = new Pagina<>(List.of("A"), 0, 10, 1);
        List<String> contenido = pagina.contenido();
        assertThrows(UnsupportedOperationException.class, () -> contenido.add("B"));
    }
}
