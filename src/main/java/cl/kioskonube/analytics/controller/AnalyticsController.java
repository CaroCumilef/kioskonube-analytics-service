package cl.kioskonube.analytics.controller;

import cl.kioskonube.analytics.dto.MetricasSnapshot;
import cl.kioskonube.analytics.dto.RecomendacionesResponse;
import cl.kioskonube.analytics.service.MetricasService;
import cl.kioskonube.analytics.service.RecomendacionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AnalyticsController {

    private final RecomendacionService recomendaciones;
    private final MetricasService metricas;

    public AnalyticsController(RecomendacionService recomendaciones, MetricasService metricas) {
        this.recomendaciones = recomendaciones;
        this.metricas = metricas;
    }

    /** Productos recomendados para el usuario del JWT */
    @GetMapping("/recomendaciones")
    public RecomendacionesResponse recomendaciones(@AuthenticationPrincipal Jwt jwt) {
        return recomendaciones.recomendar(jwt.getSubject());
    }

    /** Foto de las métricas (el dashboard las recibe en vivo por WebSocket) */
    @GetMapping("/metricas")
    public MetricasSnapshot metricas() {
        return metricas.snapshot();
    }
}
