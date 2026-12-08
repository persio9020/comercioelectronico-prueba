package co.com.comercioelectronico.dominio.valor;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Getter
@EqualsAndHashCode
@ToString
public final class Dinero {

    private static final int ESCALA = 2;
    private static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    private final BigDecimal valor;
    private final String moneda;

    public Dinero(BigDecimal valor, String moneda) {
        Objects.requireNonNull(valor, "El valor monetario es obligatorio");
        Objects.requireNonNull(moneda, "La moneda es obligatoria");

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El valor monetario no puede ser negativo");
        }
        if (moneda.isBlank()) {
            throw new IllegalArgumentException("La moneda no puede estar vacía");
        }

        this.valor = valor.setScale(ESCALA, REDONDEO);
        this.moneda = moneda;
    }

    public static Dinero pesosColombianos(BigDecimal valor) {
        return new Dinero(valor, "COP");
    }

    public Dinero sumar(Dinero otro) {
        validarMismaMoneda(otro);
        return new Dinero(valor.add(otro.valor), moneda);
    }

    public Dinero restar(Dinero otro) {
        validarMismaMoneda(otro);
        if (valor.compareTo(otro.valor) < 0) {
            throw new IllegalArgumentException("El resultado no puede ser negativo");
        }
        return new Dinero(valor.subtract(otro.valor), moneda);
    }

    public Dinero multiplicar(BigDecimal factor) {
        Objects.requireNonNull(factor, "El factor es obligatorio");
        if (factor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El factor no puede ser negativo");
        }
        return new Dinero(valor.multiply(factor), moneda);
    }

    private void validarMismaMoneda(Dinero otro) {
        Objects.requireNonNull(otro, "El dinero a comparar es obligatorio");
        if (!moneda.equals(otro.moneda)) {
            throw new IllegalArgumentException("No se pueden operar valores de monedas diferentes");
        }
    }
}
