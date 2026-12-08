package co.com.comercioelectronico.dominio.valor;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@EqualsAndHashCode
@ToString
public final class Cantidad {

    private final int valor;

    public Cantidad(int valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        this.valor = valor;
    }

    public Cantidad sumar(Cantidad otra) {
        if (otra == null) {
            throw new IllegalArgumentException("La cantidad a sumar es obligatoria");
        }
        return new Cantidad(Math.addExact(valor, otra.valor));
    }

    public Cantidad restar(Cantidad otra) {
        if (otra == null) {
            throw new IllegalArgumentException("La cantidad a restar es obligatoria");
        }
        if (otra.valor > valor) {
            throw new IllegalArgumentException("El resultado no puede ser negativo");
        }
        return new Cantidad(valor - otra.valor);
    }

    public boolean esMayorQue(Cantidad otra) {
        if (otra == null) {
            throw new IllegalArgumentException("La cantidad a comparar es obligatoria");
        }
        return valor > otra.valor;
    }
}
