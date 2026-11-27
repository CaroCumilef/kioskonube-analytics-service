package cl.kioskonube.analytics.messaging.consumer;

import cl.kioskonube.analytics.config.AnalyticsKafkaProperties;
import cl.kioskonube.analytics.messaging.event.EventoNavegacion;
import cl.kioskonube.analytics.messaging.event.EventoPago;
import cl.kioskonube.analytics.service.MetricasService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Consumer group "analytics-metricas" sobre los DOS tópicos (navegación y pagos).
 * Es un grupo distinto al de recomendaciones: ambos reciben TODOS los eventos (publish/subscribe en Kafka).
 * Las métricas viven en memoria; al iniciar el consumidor vuelve al inicio de lo retenido
 * (retention.ms) para reconstruirlas: así se aprovecha que Kafka guarda los eventos.
 */
@Component
public class MetricasConsumer implements ConsumerSeekAware {

    private static final Logger log = LoggerFactory.getLogger(MetricasConsumer.class);

    private final LectorEventos lector;
    private final MetricasService metricas;
    private final String topicoNavegacion;
    private final AtomicBoolean reconstruido = new AtomicBoolean(false);

    public MetricasConsumer(LectorEventos lector, MetricasService metricas, AnalyticsKafkaProperties props) {
        this.lector = lector;
        this.metricas = metricas;
        this.topicoNavegacion = props.topicos().navegacion();
    }

    @Override
    public void onPartitionsAssigned(Map<TopicPartition, Long> asignaciones, ConsumerSeekCallback callback) {
        if (reconstruido.compareAndSet(false, true)) {
            log.info("[metricas] Reconstruyendo métricas desde el inicio de lo retenido: {}", asignaciones.keySet());
            callback.seekToBeginning(asignaciones.keySet());
        }
    }

    @KafkaListener(id = "metricas-listener",
            groupId = "${kioskonube.kafka.grupos.metricas}",
            topics = {"${kioskonube.kafka.topicos.navegacion}", "${kioskonube.kafka.topicos.pagos}"},
            concurrency = "1")
    public void consumir(ConsumerRecord<String, String> registro) {
        if (registro.topic().equals(topicoNavegacion)) {
            EventoNavegacion e = lector.leer(registro.value(), EventoNavegacion.class);
            metricas.registrarNavegacion(e, registro.topic(), registro.partition(), registro.offset());
        } else {
            EventoPago e = lector.leer(registro.value(), EventoPago.class);
            metricas.registrarPago(e, registro.topic(), registro.partition(), registro.offset());
        }
    }
}
