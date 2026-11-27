package cl.kioskonube.analytics.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Tópicos, consumer groups y reintentos centralizados (application.yml: kioskonube.kafka). */
@Validated
@ConfigurationProperties(prefix = "kioskonube.kafka")
public record AnalyticsKafkaProperties(
        @NotNull @Valid Topicos topicos,
        @NotNull @Valid Grupos grupos,
        @Min(0) int reintentos,
        @Min(0) long esperaReintentoMs
) {
    public record Topicos(@NotBlank String navegacion, @NotBlank String pagos) {
    }

    public record Grupos(@NotBlank String recomendaciones, @NotBlank String metricas) {
    }
}
