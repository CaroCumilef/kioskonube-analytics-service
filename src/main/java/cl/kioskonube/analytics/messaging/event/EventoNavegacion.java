package cl.kioskonube.analytics.messaging.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

/** Contrato del tópico kioskonube.navegacion (lo publican productos-service y carrito-service). */
public record EventoNavegacion(
        @NotBlank String eventoId,
        String version,
        @NotNull TipoEventoNavegacion tipo,
        @NotBlank String usuarioId,
        @NotNull Long productoId,
        String nombreProducto,
        String categoria,
        BigDecimal precio,
        Integer cantidad,
        String origen,
        @NotNull Instant fecha
) {
}
