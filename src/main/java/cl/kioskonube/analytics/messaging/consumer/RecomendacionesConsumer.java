package cl.kioskonube.analytics.messaging.consumer;

import cl.kioskonube.analytics.messaging.event.EventoNavegacion;
import cl.kioskonube.analytics.service.RecomendacionService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumer group "analytics-recomendaciones" sobre kioskonube.navegacion.
 * concurrency = 3: un consumidor por partición, Kafka reparte las particiones (balanceo de carga).
 * Si un consumidor cae, sus particiones se reasignan a los demás (resiliencia).
 */
@Component
public class RecomendacionesConsumer {

    private static final Logger log = LoggerFactory.getLogger(RecomendacionesConsumer.class);

    private final LectorEventos lector;
    private final RecomendacionService service;

    public RecomendacionesConsumer(LectorEventos lector, RecomendacionService service) {
        this.lector = lector;
        this.service = service;
    }

    @KafkaListener(id = "recomendaciones-listener",
            groupId = "${kioskonube.kafka.grupos.recomendaciones}",
            topics = "${kioskonube.kafka.topicos.navegacion}",
            concurrency = "3")
    public void consumir(ConsumerRecord<String, String> registro) {
        EventoNavegacion evento = lector.leer(registro.value(), EventoNavegacion.class);
        log.info("[recomendaciones] {} usuario={} producto={} particion={} offset={}",
                evento.tipo(), evento.usuarioId(), evento.productoId(), registro.partition(), registro.offset());
        service.registrar(evento);
    }
}
