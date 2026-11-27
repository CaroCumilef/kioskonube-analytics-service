package cl.kioskonube.analytics.messaging.consumer;

import cl.kioskonube.analytics.exception.EventoInvalidoException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Convierte el JSON recibido de Kafka en un DTO tipado y lo valida.
 * Campos desconocidos se ignoran (compatibilidad hacia adelante del contrato).
 */
@Component
public class LectorEventos {

    private final JsonMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();
    private final Validator validator;

    public LectorEventos(Validator validator) {
        this.validator = validator;
    }

    public <T> T leer(String json, Class<T> tipo) {
        T evento;
        try {
            evento = mapper.readValue(json, tipo);
        } catch (Exception e) {
            throw new EventoInvalidoException("JSON inválido para " + tipo.getSimpleName() + ": " + e.getMessage(), e);
        }
        Set<ConstraintViolation<T>> errores = validator.validate(evento);
        if (!errores.isEmpty()) {
            String detalle = errores.stream().map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted().collect(Collectors.joining(", "));
            throw new EventoInvalidoException("Evento " + tipo.getSimpleName() + " inválido: " + detalle, null);
        }
        return evento;
    }
}
