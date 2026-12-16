package cl.kioskonube.analytics.messaging.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

/** Contrato del tópico kioskonube.pagos (lo publica pagos-service). */
public record EventoPago(
        @NotBlank String eventoId,
        String version,
        @NotNull TipoEventoPago tipo,
        Long pagoId,
        @NotNull Long ordenId,
        String usuarioId,
        BigDecimal monto,
        String tarjetaUltimos4,
        int intentosEnVentana,
        String tipoAlerta,
        String motivo,
        @NotNull Instant fecha
) {
}
