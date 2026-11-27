package cl.kioskonube.analytics.service;

import cl.kioskonube.analytics.domain.Interaccion;
import cl.kioskonube.analytics.domain.ProductoConocido;
import cl.kioskonube.analytics.dto.RecomendacionesResponse;
import cl.kioskonube.analytics.messaging.event.EventoNavegacion;
import cl.kioskonube.analytics.repository.InteraccionRepository;
import cl.kioskonube.analytics.repository.ProductoConocidoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Recomendaciones basadas en el historial de navegación:
 * 1) toma las categorías de los últimos productos que vio/agregó el usuario,
 * 2) sugiere productos de esas categorías que aún no ha visto, ordenados por popularidad,
 * 3) completa con los más populares de la tienda.
 * Lógica de negocio separada de la mensajería (no conoce Kafka).
 */
@Service
public class RecomendacionService {

    private static final Logger log = LoggerFactory.getLogger(RecomendacionService.class);
    private static final int MAXIMO = 4;

    private final InteraccionRepository interacciones;
    private final ProductoConocidoRepository productos;

    public RecomendacionService(InteraccionRepository interacciones, ProductoConocidoRepository productos) {
        this.interacciones = interacciones;
        this.productos = productos;
    }

    @Transactional
    public void registrar(EventoNavegacion e) {
        if (interacciones.existsByEventoId(e.eventoId())) {
            log.info("[recomendaciones] Evento duplicado ignorado eventoId={}", e.eventoId());
            return;
        }
        interacciones.save(new Interaccion(e.eventoId(), e.usuarioId(), e.productoId(), e.tipo().name(), e.fecha()));

        ProductoConocido p = productos.findById(e.productoId()).orElseGet(() -> new ProductoConocido(e.productoId()));
        p.actualizarDatos(e.nombreProducto(), e.categoria(), e.precio());
        switch (e.tipo()) {
            case PRODUCTO_VISTO -> p.sumarVista();
            case CARRITO_AGREGADO -> p.sumarAgregado();
            case CHECKOUT -> p.sumarComprado(e.cantidad() == null ? 1 : e.cantidad());
            case CARRITO_QUITADO -> { }
        }
        productos.save(p);
    }

    @Transactional(readOnly = true)
    public RecomendacionesResponse recomendar(String usuarioId) {
        List<Interaccion> recientes = interacciones.findTop20ByUsuarioIdOrderByFechaDesc(usuarioId);
        Set<Long> vistos = recientes.stream().map(Interaccion::getProductoId).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, ProductoConocido> conocidos = productos.findAllById(vistos).stream()
                .collect(Collectors.toMap(ProductoConocido::getProductoId, Function.identity()));

        Set<String> categorias = new LinkedHashSet<>();
        for (Long id : vistos) {
            ProductoConocido p = conocidos.get(id);
            if (p != null && p.getCategoria() != null) {
                categorias.add(p.getCategoria());
            }
        }

        List<RecomendacionesResponse.Recomendacion> resultado = new ArrayList<>();
        Set<Long> incluidos = new LinkedHashSet<>(vistos);
        if (!categorias.isEmpty()) {
            for (ProductoConocido p : productos.findByCategoriaInOrderByVistasDesc(categorias)) {
                if (resultado.size() >= MAXIMO) break;
                if (incluidos.add(p.getProductoId())) {
                    resultado.add(recomendacion(p, "Porque te interesó " + p.getCategoria()));
                }
            }
        }
        for (ProductoConocido p : productos.findTop10ByOrderByVistasDesc()) {
            if (resultado.size() >= MAXIMO) break;
            if (p.getNombre() != null && incluidos.add(p.getProductoId())) {
                resultado.add(recomendacion(p, "Popular en KioskoNube"));
            }
        }
        return new RecomendacionesResponse(List.copyOf(categorias), resultado);
    }

    private RecomendacionesResponse.Recomendacion recomendacion(ProductoConocido p, String motivo) {
        return new RecomendacionesResponse.Recomendacion(p.getProductoId(), p.getNombre(), p.getCategoria(), p.getPrecio(), motivo);
    }
}
