package cl.kioskonube.analytics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

/** Historial de navegación por usuario (base de las recomendaciones). eventoId único = idempotencia. */
@Entity
@Table(name = "interacciones", indexes = @Index(name = "idx_interacciones_usuario_fecha", columnList = "usuario_id, fecha"))
public class Interaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "evento_id", nullable = false, unique = true, length = 64)
    private String eventoId;

    @Column(name = "usuario_id", nullable = false, length = 100)
    private String usuarioId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(nullable = false)
    private Instant fecha;

    protected Interaccion() {
    }

    public Interaccion(String eventoId, String usuarioId, Long productoId, String tipo, Instant fecha) {
        this.eventoId = eventoId;
        this.usuarioId = usuarioId;
        this.productoId = productoId;
        this.tipo = tipo;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public String getEventoId() { return eventoId; }
    public String getUsuarioId() { return usuarioId; }
    public Long getProductoId() { return productoId; }
    public String getTipo() { return tipo; }
    public Instant getFecha() { return fecha; }
}
