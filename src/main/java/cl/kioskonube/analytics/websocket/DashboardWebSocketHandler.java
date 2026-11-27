package cl.kioskonube.analytics.websocket;

import cl.kioskonube.analytics.service.MetricasService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Envía las métricas al dashboard por WebSocket: al conectarse y luego cada segundo. */
@Component
public class DashboardWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(DashboardWebSocketHandler.class);

    private final MetricasService metricas;
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final Map<String, WebSocketSession> sesiones = new ConcurrentHashMap<>();

    public DashboardWebSocketHandler(MetricasService metricas) {
        this.metricas = metricas;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        WebSocketSession segura = new ConcurrentWebSocketSessionDecorator(session, 5000, 256 * 1024);
        sesiones.put(session.getId(), segura);
        log.info("[websocket] Dashboard conectado sesiones={}", sesiones.size());
        enviar(segura, json());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sesiones.remove(session.getId());
    }

    @Scheduled(fixedRate = 1000)
    public void difundir() {
        if (sesiones.isEmpty()) {
            return;
        }
        String json = json();
        sesiones.values().forEach(s -> enviar(s, json));
    }

    private String json() {
        return mapper.writeValueAsString(metricas.snapshot());
    }

    private void enviar(WebSocketSession s, String json) {
        try {
            if (s.isOpen()) {
                s.sendMessage(new TextMessage(json));
            }
        } catch (Exception e) {
            log.warn("[websocket] No se pudo enviar a la sesión {}: {}", s.getId(), e.getMessage());
            sesiones.remove(s.getId());
        }
    }
}
