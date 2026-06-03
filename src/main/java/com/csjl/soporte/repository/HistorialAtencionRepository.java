package com.csjl.soporte.repository;

import com.csjl.soporte.model.HistorialAtencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HistorialAtencionRepository extends JpaRepository<HistorialAtencion, Long> {
    List<HistorialAtencion> findByTicketIdOrderByCreadoEnAsc(Long ticketId);
}
