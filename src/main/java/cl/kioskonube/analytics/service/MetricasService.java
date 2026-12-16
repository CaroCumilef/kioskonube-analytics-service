package cl.kioskonube.analytics.service;

import cl.kioskonube.analytics.dto.MetricasSnapshot;
import cl.kioskonube.analytics.messaging.event.EventoNavegacion;
import cl.kioskonube.analytics.messaging.event.EventoPago;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Métricas analíticas en tiempo real calculadas a partir del flujo de eventos (en memoria). */
@Service
public class MetricasService {

    private static final int MAX_RECIENTES = 10;
    private static final int MAX_ALERTAS = 5;

    private final AtomicLong totalEventos = new AtomicLong();
    private final AtomicLong vistas = new AtomicLong();
    private final AtomicLong agregados = new AtomicLong();
    private final AtomicLong comprados = new AtomicLong();
    private final AtomicLong pagosAprobados = new AtomicLong();
    private final AtomicLong pagosRechazados = new AtomicLong();
    private final AtomicLong alertasFraude = new AtomicLong();
    private BigDecimal montoAprobado = BigDecimal.ZERO;

    private final Map<Long, String> nombres = new ConcurrentHashMap<>();
    private final Map<Long, AtomicLong> vistasPorProducto = new ConcurrentHashMap<>();
    private final Deque<Instant> ultimoMinuto = new ArrayDeque<>();
    private final Deque<MetricasSnapshot.EventoReciente> recientes = new ArrayDeque<>();
    private final Deque<MetricasSnapshot.Alerta> alertas = new ArrayDeque<>();

    public void registrarNavegacion(EventoNavegacion e, String topico, int particion, long offset) {
        totalEventos.incrementAndGet();
        if (e.nombreProducto() != null) {
            nombres.put(e.productoId(), e.nombreProducto());
        }
        switch (e.tipo()) {
            case PRODUCTO_VISTO -> {
                vistas.incrementAndGet();
                vistasPorProducto.computeIfAbsent(e.productoId(), k -> new AtomicLong()).incrementAndGet();
            }
            case CARRITO_AGREGADO -> agregados.incrementAndGet();
            case CHECKOUT -> comprados.addAndGet(e.cantidad() == null ? 1 : e.cantidad());
            case CARRITO_QUITADO -> { }
        }
        registrarReciente(e.tipo().name(), nombreDe(e.productoId()), topico, particion, offset, e.fecha());
    }

    public void registrarPago(EventoPago e, String topico, int particion, long offset) {
        totalEventos.incrementAndGet();
        switch (e.tipo()) {
            case PAGO_APROBADO -> {
                pagosAprobados.incrementAndGet();
                synchronized (this) {
                    montoAprobado = montoAprobado.add(e.monto() == null ? BigDecimal.ZERO : e.monto());
                }
            }
            case PAGO_RECHAZADO -> pagosRechazados.incrementAndGet();
            case ALERTA_FRAUDE -> {
                alertasFraude.incrementAndGet();
                synchronized (alertas) {
                    alertas.addFirst(new MetricasSnapshot.Alerta(e.ordenId(), "**** " + e.tarjetaUltimos4(),
                            e.tipoAlerta() == null ? "REPETICION_TARJETA" : e.tipoAlerta(),
                            e.intentosEnVentana(), e.motivo(), e.fecha()));
                    while (alertas.size() > MAX_ALERTAS) alertas.removeLast();
                }
            }
        }
        registrarReciente(e.tipo().name(), "Orden #" + e.ordenId() + " · tarjeta ****" + e.tarjetaUltimos4(),
                topico, particion, offset, e.fecha());
    }

    public MetricasSnapshot snapshot() {
        Instant ahora = Instant.now();
        long porMinuto;
        synchronized (ultimoMinuto) {
            Instant limite = ahora.minus(Duration.ofMinutes(1));
            while (!ultimoMinuto.isEmpty() && ultimoMinuto.peekFirst().isBefore(limite)) ultimoMinuto.pollFirst();
            porMinuto = ultimoMinuto.size();
        }
        List<MetricasSnapshot.ProductoTop> top = vistasPorProducto.entrySet().stream()
                .sorted(Comparator.comparingLong((Map.Entry<Long, AtomicLong> en) -> en.getValue().get()).reversed())
                .limit(5)
                .map(en -> new MetricasSnapshot.ProductoTop(en.getKey(), nombreDe(en.getKey()), en.getValue().get()))
                .toList();
        List<MetricasSnapshot.Alerta> ultimasAlertas;
        synchronized (alertas) {
            ultimasAlertas = List.copyOf(alertas);
        }
        List<MetricasSnapshot.EventoReciente> ultimos;
        synchronized (recientes) {
            ultimos = List.copyOf(recientes);
        }
        BigDecimal monto;
        synchronized (this) {
            monto = montoAprobado;
        }
        return new MetricasSnapshot(totalEventos.get(), porMinuto, vistas.get(), agregados.get(), comprados.get(),
                pagosAprobados.get(), pagosRechazados.get(), alertasFraude.get(), monto, top, ultimasAlertas, ultimos, ahora);
    }

    private void registrarReciente(String tipo, String detalle, String topico, int particion, long offset, Instant fecha) {
        synchronized (ultimoMinuto) {
            ultimoMinuto.addLast(fecha);
        }
        synchronized (recientes) {
            recientes.addFirst(new MetricasSnapshot.EventoReciente(tipo, detalle, topico, particion, offset, fecha));
            while (recientes.size() > MAX_RECIENTES) recientes.removeLast();
        }
    }

    private String nombreDe(Long productoId) {
        return nombres.getOrDefault(productoId, "Producto " + productoId);
    }
}
