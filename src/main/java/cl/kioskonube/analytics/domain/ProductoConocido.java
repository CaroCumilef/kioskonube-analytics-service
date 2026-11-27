package cl.kioskonube.analytics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Vista materializada del catálogo construida SOLO con eventos (no consulta a productos-service). */
@Entity
@Table(name = "productos_conocidos")
public class ProductoConocido {

    @Id
    @Column(name = "producto_id")
    private Long productoId;

    @Column(length = 150)
    private String nombre;

    @Column(length = 60)
    private String categoria;

    @Column(precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private long vistas;

    @Column(nullable = false)
    private long agregados;

    @Column(nullable = false)
    private long comprados;

    protected ProductoConocido() {
    }

    public ProductoConocido(Long productoId) {
        this.productoId = productoId;
    }

    public void actualizarDatos(String nombre, String categoria, BigDecimal precio) {
        if (nombre != null) this.nombre = nombre;
        if (categoria != null) this.categoria = categoria;
        if (precio != null) this.precio = precio;
    }

    public void sumarVista() { vistas++; }
    public void sumarAgregado() { agregados++; }
    public void sumarComprado(int cantidad) { comprados += cantidad; }

    public Long getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public long getVistas() { return vistas; }
    public long getAgregados() { return agregados; }
    public long getComprados() { return comprados; }
}
