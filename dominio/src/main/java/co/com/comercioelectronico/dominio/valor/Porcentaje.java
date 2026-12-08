package co.com.comercioelectronico.dominio.valor;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@EqualsAndHashCode
@ToString
public final class Porcentaje {

    private static final BigDecimal MINIMO = BigDecimal.ZERO;
    private static final BigDecimal MAXIMO = new BigDecimal("100");

    private final BigDecimal valor;

    public Porcentaje(BigDecimal valor) {
        Objects.requireNonNull(valor, "El porcentaje es obligatorio");

        if (valor.compareTo(MINIMO) < 0 || valor.compareTo(MAXIMO) > 0) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100");
        }

        this.valor = valor.stripTrailingZeros();
    }

    public BigDecimal comoFactor() {
        return valor.divide(new BigDecimal("100"));
    }
}
