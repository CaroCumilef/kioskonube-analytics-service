package cl.kioskonube.analytics.repository;

import cl.kioskonube.analytics.domain.Interaccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteraccionRepository extends JpaRepository<Interaccion, Long> {

    boolean existsByEventoId(String eventoId);

    List<Interaccion> findTop20ByUsuarioIdOrderByFechaDesc(String usuarioId);
}
