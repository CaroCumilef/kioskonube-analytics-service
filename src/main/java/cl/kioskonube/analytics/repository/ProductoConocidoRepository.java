package cl.kioskonube.analytics.repository;

import cl.kioskonube.analytics.domain.ProductoConocido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProductoConocidoRepository extends JpaRepository<ProductoConocido, Long> {

    List<ProductoConocido> findByCategoriaInOrderByVistasDesc(Collection<String> categorias);

    List<ProductoConocido> findTop10ByOrderByVistasDesc();
}
