package cl.kioskonube.analytics.dto;

import java.math.BigDecimal;
import java.util.List;

public record RecomendacionesResponse(List<String> basadoEnCategorias, List<Recomendacion> productos) {

    public record Recomendacion(Long productoId, String nombre, String categoria, BigDecimal precio, String motivo) {
    }
}
