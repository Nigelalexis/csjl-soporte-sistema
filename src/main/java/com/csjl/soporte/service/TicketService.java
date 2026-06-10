package com.csjl.soporte.service;

import com.csjl.soporte.model.*;
import com.csjl.soporte.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final TecnicoRepository tecnicoRepository;
    private final HistorialAtencionRepository historialRepository;
    private final UsuarioRepository usuarioRepository;

    /** Crea una incidencia y su ticket automáticamente */
    public Ticket crearIncidenciaConTicket(String titulo, String descripcion,
                                            Incidencia.TipoIncidencia tipo,
                                            Incidencia.Prioridad prioridad,
                                            Long usuarioId, Long equipoId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Incidencia incidencia = new Incidencia();
        incidencia.setTitulo(titulo);
        incidencia.setDescripcion(descripcion);
        incidencia.setTipo(tipo);
        incidencia.setPrioridad(prioridad);
        incidencia.setEstado(Incidencia.EstadoIncidencia.PENDIENTE);
        incidencia.setUsuario(usuario);

        if (equipoId != null) {

            // equipo set via service layer if needed
        }

        incidencia = incidenciaRepository.save(incidencia);

        Ticket ticket = new Ticket();
        ticket.setNumeroTicket(generarNumeroTicket());
        ticket.setIncidencia(incidencia);
        ticket.setEstado(Ticket.EstadoTicket.PENDIENTE);
        ticket.setPrioridad(Ticket.Prioridad.valueOf(prioridad.name()));
        ticket = ticketRepository.save(ticket);

        registrarHistorial(ticket, "CREACION", "Ticket creado automáticamente", null, "PENDIENTE", usuario);
        return ticket;
    }

    /** Asigna un técnico a un ticket */
    public Ticket asignarTecnico(Long ticketId, Long tecnicoId, Long coordinadorId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        Tecnico tecnico = tecnicoRepository.findById(tecnicoId)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));
        Usuario coordinador = usuarioRepository.findById(coordinadorId)
                .orElseThrow(() -> new RuntimeException("Coordinador no encontrado"));

        String estadoAnterior = ticket.getEstado().name();
        ticket.setTecnico(tecnico);
        ticket.setEstado(Ticket.EstadoTicket.ASIGNADO);
        ticket.setFechaAsignacion(LocalDateTime.now());

        // Actualizar incidencia
        ticket.getIncidencia().setEstado(Incidencia.EstadoIncidencia.ASIGNADO);
        incidenciaRepository.save(ticket.getIncidencia());

        ticket = ticketRepository.save(ticket);
        registrarHistorial(ticket, "ASIGNACION", "Ticket asignado a " + tecnico.getUsuario().getNombreCompleto(),
                estadoAnterior, "ASIGNADO", coordinador);
        return ticket;
    }

    /** El técnico inicia la atención */
    public Ticket iniciarAtencion(Long ticketId, Long tecnicoId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        Usuario tecnicoUser = usuarioRepository.findById(tecnicoId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String estadoAnterior = ticket.getEstado().name();
        ticket.setEstado(Ticket.EstadoTicket.EN_PROCESO);
        ticket.setFechaAtencion(LocalDateTime.now());
        ticket.getIncidencia().setEstado(Incidencia.EstadoIncidencia.EN_PROCESO);
        incidenciaRepository.save(ticket.getIncidencia());

        ticket = ticketRepository.save(ticket);
        registrarHistorial(ticket, "ATENCION", "Técnico inicia atención del ticket",
                estadoAnterior, "EN_PROCESO", tecnicoUser);
        return ticket;
    }

    /** Cierra el ticket con la solución aplicada */
    
    public Ticket cerrarTicket(Long ticketId, String solucion, String observaciones, Long usuarioId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String estadoAnterior = ticket.getEstado().name();
        ticket.setEstado(Ticket.EstadoTicket.CERRADO);
        ticket.setFechaCierre(LocalDateTime.now());
        ticket.setSolucionAplicada(solucion);
        ticket.setObservaciones(observaciones);
        ticket.getIncidencia().setEstado(Incidencia.EstadoIncidencia.CERRADO);
        incidenciaRepository.save(ticket.getIncidencia());

        ticket = ticketRepository.save(ticket);
        registrarHistorial(ticket, "CIERRE", "Ticket cerrado. Solución: " + solucion,
                estadoAnterior, "CERRADO", usuario);
        return ticket;
    }
    
    public Ticket editarTicket(Long id,
                           String titulo,
                           String descripcion,
                           String tipo,
                           Ticket.Prioridad prioridad,
                           Ticket.EstadoTicket estado,
                           String observaciones) {

    Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

    // Actualizar Ticket
    ticket.setPrioridad(prioridad);
    ticket.setEstado(estado);
    ticket.setObservaciones(observaciones);
    ticket.setActualizadoEn(LocalDateTime.now());

    // Actualizar Incidencia
    Incidencia incidencia = ticket.getIncidencia();

    incidencia.setTitulo(titulo);
    incidencia.setDescripcion(descripcion);
    incidencia.setTipo(Incidencia.TipoIncidencia.valueOf(tipo));

    incidenciaRepository.save(incidencia);

    return ticketRepository.save(ticket);
}

    public List<Ticket> listarTodos() {
    return ticketRepository.findByEliminadoFalseOrderByCreadoEnDesc();
    }

    public List<Ticket> listarEliminados() {
    return ticketRepository.findByEliminadoTrueOrderByFechaEliminacionDesc();
    }
    
    public List<Ticket> listarPorEstado(Ticket.EstadoTicket estado) {
        return ticketRepository.findByEstadoOrderByCreadoEnDesc(estado);
    }

    public List<Ticket> listarPorTecnico(Long tecnicoId) {
        return ticketRepository.findByTecnicoIdOrderByCreadoEnDesc(tecnicoId);
    }

    public List<Ticket> listarPorUsuario(Long usuarioId) {
        return ticketRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId);
    }

    public Ticket buscarPorId(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado: " + id));
    }

    public List<HistorialAtencion> obtenerHistorial(Long ticketId) {
        return historialRepository.findByTicketIdOrderByCreadoEnAsc(ticketId);
    }

    /** Estadísticas para el dashboard */
    public Map<String, Long> obtenerEstadisticas() {
        return Map.of(
            "pendientes",   ticketRepository.countByEstado(Ticket.EstadoTicket.PENDIENTE),
            "asignados",    ticketRepository.countByEstado(Ticket.EstadoTicket.ASIGNADO),
            "enProceso",    ticketRepository.countByEstado(Ticket.EstadoTicket.EN_PROCESO),
            "resueltos",    ticketRepository.countByEstado(Ticket.EstadoTicket.RESUELTO),
            "cerrados",     ticketRepository.countByEstado(Ticket.EstadoTicket.CERRADO),
            "total",        ticketRepository.count()
        );
    }

    private String generarNumeroTicket() {
        String año = String.valueOf(LocalDateTime.now().getYear());
        long total = ticketRepository.count() + 1;
        return String.format("TK-%s-%03d", año, total);
    }

    private void registrarHistorial(Ticket ticket, String accion, String descripcion,
                                     String estadoAnterior, String estadoNuevo, Usuario usuario) {
        HistorialAtencion h = new HistorialAtencion();
        h.setTicket(ticket);
        h.setAccion(accion);
        h.setDescripcion(descripcion);
        h.setEstadoAnterior(estadoAnterior);
        h.setEstadoNuevo(estadoNuevo);
        h.setUsuario(usuario);
        historialRepository.save(h);
    }
    
    public void eliminarTicket(Long id) {
    Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

    ticket.setEliminado(true);
    ticket.setFechaEliminacion(LocalDateTime.now());

    ticketRepository.save(ticket);
}
}
