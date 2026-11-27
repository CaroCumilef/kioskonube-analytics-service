package cl.kioskonube.analytics.config;

import cl.kioskonube.analytics.exception.EventoInvalidoException;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Manejo de errores de los consumidores Kafka (Spring Boot lo aplica a todos los @KafkaListener):
 *  - Error temporal (ej. la base de datos no responde): reintenta N veces con espera fija.
 *  - Error definitivo (payload inválido): no reintenta.
 *  - Si se agotan los reintentos, el mensaje se publica en <tópico>.DLT y el consumidor sigue con el siguiente,
 *    así un mensaje defectuoso nunca bloquea la partición.
 */
@Configuration
public class KafkaConsumerConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerConfig.class);

    @Bean
    public CommonErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate, AnalyticsKafkaProperties props) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (registro, error) -> {
                    log.error("[kafka][DLT] Enviando a {}.DLT particion={} offset={} motivo={}",
                            registro.topic(), registro.partition(), registro.offset(), error.getMessage());
                    return new TopicPartition(registro.topic() + ".DLT", -1);
                });
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer,
                new FixedBackOff(props.esperaReintentoMs(), props.reintentos()));
        handler.addNotRetryableExceptions(EventoInvalidoException.class);
        handler.setRetryListeners((registro, error, intento) ->
                log.warn("[kafka] Falló el procesamiento topico={} particion={} offset={} intento={} error={}",
                        registro.topic(), registro.partition(), registro.offset(), intento, error.getMessage()));
        return handler;
    }
}
