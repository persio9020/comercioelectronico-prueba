package co.com.comercioelectronico.dominio.valor;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@EqualsAndHashCode
@ToString
public final class RangoFechas {

    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;

    public RangoFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        Objects.requireNonNull(fechaInicio, "La fecha inicial es obligatoria");
        Objects.requireNonNull(fechaFin, "La fecha final es obligatoria");

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial");
        }

        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public boolean contiene(LocalDateTime fecha) {
        Objects.requireNonNull(fecha, "La fecha a validar es obligatoria");
        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
    }
}
