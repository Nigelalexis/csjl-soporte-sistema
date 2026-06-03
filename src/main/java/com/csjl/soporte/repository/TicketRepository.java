package com.csjl.soporte.repository;

import com.csjl.soporte.model.Ticket;
import com.csjl.soporte.model.Ticket.EstadoTicket;
import com.csjl.soporte.model.Ticket.Prioridad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByNumeroTicket(String numeroTicket);

    List<Ticket> findByEstadoOrderByCreadoEnDesc(EstadoTicket estado);

    List<Ticket> findByTecnicoIdOrderByCreadoEnDesc(Long tecnicoId);

    List<Ticket> findByPrioridadOrderByCreadoEnDesc(Prioridad prioridad);

    List<Ticket> findByEstadoNotOrderByCreadoEnDesc(EstadoTicket estado);
    
    List<Ticket> findByEliminadoFalseOrderByCreadoEnDesc();
    
    List<Ticket> findByEliminadoTrueOrderByFechaEliminacionDesc();

    @Query("SELECT t FROM Ticket t WHERE t.incidencia.usuario.id = :usuarioId ORDER BY t.creadoEn DESC")
    List<Ticket> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.estado = :estado")
    long countByEstado(EstadoTicket estado);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.tecnico.id = :tecnicoId AND t.estado NOT IN ('CERRADO','RESUELTO')")
    long countActivosByTecnico(Long tecnicoId);

    @Query("SELECT t FROM Ticket t ORDER BY t.creadoEn DESC")
    List<Ticket> findAllOrderByCreadoEnDesc();
}
