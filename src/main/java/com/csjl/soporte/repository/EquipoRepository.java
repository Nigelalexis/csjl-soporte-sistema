package com.csjl.soporte.repository;

import com.csjl.soporte.model.EquipoTecnologico;
import com.csjl.soporte.model.EquipoTecnologico.EstadoEquipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EquipoRepository extends JpaRepository<EquipoTecnologico, Long> {
    Optional<EquipoTecnologico> findByCodigo(String codigo);
    List<EquipoTecnologico> findByEstado(EstadoEquipo estado);
    List<EquipoTecnologico> findByArea(String area);
}
