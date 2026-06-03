package com.csjl.soporte.repository;

import com.csjl.soporte.model.RepuestoTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RepuestoTicketRepository extends JpaRepository<RepuestoTicket, Long> {
    List<RepuestoTicket> findByTicketId(Long ticketId);
}
