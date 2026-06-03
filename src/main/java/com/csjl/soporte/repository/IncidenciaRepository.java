package com.csjl.soporte.repository;

import com.csjl.soporte.model.Incidencia;
import com.csjl.soporte.model.Incidencia.EstadoIncidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByEstadoOrderByCreadoEnDesc(EstadoIncidencia estado);
    List<Incidencia> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);
    List<Incidencia> findAllByOrderByCreadoEnDesc();

    @Query("SELECT COUNT(i) FROM Incidencia i WHERE i.tipo = :tipo")
    long countByTipo(Incidencia.TipoIncidencia tipo);
}
