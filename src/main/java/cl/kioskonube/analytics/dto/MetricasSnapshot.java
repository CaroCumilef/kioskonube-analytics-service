package cl.kioskonube.analytics.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Lo que el dashboard recibe por WebSocket cada segundo. */
public record MetricasSnapshot(
        long totalEventos,
        long eventosUltimoMinuto,
        long productosVistos,
        long agregadosAlCarrito,
        long productosComprados,
        long pagosAprobados,
        long pagosRechazados,
        long alertasFraude,
        BigDecimal montoAprobado,
        List<ProductoTop> topProductos,
        List<Alerta> ultimasAlertas,
        List<EventoReciente> ultimosEventos,
        Instant actualizado
) {
    public record ProductoTop(Long productoId, String nombre, long vistas) {
    }

    public record Alerta(Long ordenId, String tarjeta, String tipo, int intentos, String motivo, Instant fecha) {
    }

    public record EventoReciente(String tipo, String detalle, String topico, int particion, long offset, Instant fecha) {
    }
}
