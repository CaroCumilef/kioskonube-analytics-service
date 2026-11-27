package cl.kioskonube.analytics;

import cl.kioskonube.analytics.exception.EventoInvalidoException;
import cl.kioskonube.analytics.messaging.consumer.LectorEventos;
import cl.kioskonube.analytics.messaging.event.EventoNavegacion;
import cl.kioskonube.analytics.messaging.event.TipoEventoNavegacion;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Un payload defectuoso debe rechazarse (irá a la DLT) sin detener el consumidor. */
class LectorEventosTest {

    private final LectorEventos lector = new LectorEventos(Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void leeUnEventoValido() {
        String json = """
                {"eventoId":"e-1","version":"1","tipo":"PRODUCTO_VISTO","usuarioId":"u-1","productoId":3,
                 "nombreProducto":"Té verde","categoria":"Té e infusiones","precio":2990,"origen":"productos-service",
                 "fecha":"2026-11-27T12:00:00Z","campoNuevo":"se ignora"}""";
        EventoNavegacion e = lector.leer(json, EventoNavegacion.class);
        assertEquals(TipoEventoNavegacion.PRODUCTO_VISTO, e.tipo());
        assertEquals(3L, e.productoId());
    }

    @Test
    void rechazaJsonMalformado() {
        assertThrows(EventoInvalidoException.class, () -> lector.leer("esto no es json", EventoNavegacion.class));
    }

    @Test
    void rechazaEventoSinCamposObligatorios() {
        assertThrows(EventoInvalidoException.class,
                () -> lector.leer("{\"tipo\":\"PRODUCTO_VISTO\"}", EventoNavegacion.class));
    }
}
