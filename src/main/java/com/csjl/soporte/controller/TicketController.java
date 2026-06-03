package com.csjl.soporte.controller;

import com.csjl.soporte.dto.ApiResponseDto;
import com.csjl.soporte.model.*;
import com.csjl.soporte.repository.IncidenciaRepository;
import com.csjl.soporte.service.TicketService;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {

    private final TicketService ticketService;
    private final IncidenciaRepository incidenciaRepository;

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<Ticket>>> listar() {
        return ResponseEntity.ok(ApiResponseDto.ok(ticketService.listarTodos()));
    }

    @GetMapping("/eliminados")
    public ResponseEntity<ApiResponseDto<List<Ticket>>> eliminados() {
    return ResponseEntity.ok(ApiResponseDto.ok(ticketService.listarEliminados()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Ticket>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponseDto.ok(ticketService.buscarPorId(id)));
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<ApiResponseDto<Map<String, Long>>> estadisticas() {
        return ResponseEntity.ok(ApiResponseDto.ok(ticketService.obtenerEstadisticas()));
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<ApiResponseDto<List<HistorialAtencion>>> historial(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponseDto.ok(ticketService.obtenerHistorial(id)));
    }

    @PostMapping("/incidencia")
    public ResponseEntity<ApiResponseDto<Ticket>> crearDesdeIncidencia(
            @RequestBody Map<String, Object> body) {
        try {
            String titulo       = (String) body.get("titulo");
            String descripcion  = (String) body.get("descripcion");
            String tipo         = (String) body.get("tipo");
            String prioridad    = (String) body.get("prioridad");
            Long usuarioId      = Long.valueOf(body.get("usuarioId").toString());
            Long equipoId       = body.get("equipoId") != null
                                  ? Long.valueOf(body.get("equipoId").toString()) : null;

            Ticket t = ticketService.crearIncidenciaConTicket(
                titulo, descripcion,
                Incidencia.TipoIncidencia.valueOf(tipo),
                Incidencia.Prioridad.valueOf(prioridad),
                usuarioId, equipoId
            );
            return ResponseEntity.ok(ApiResponseDto.ok("Ticket creado correctamente", t));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/asignar")
    public ResponseEntity<ApiResponseDto<Ticket>> asignar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        try {
            Long tecnicoId     = Long.valueOf(body.get("tecnicoId").toString());
            Long coordinadorId = Long.valueOf(body.get("coordinadorId").toString());
            Ticket t = ticketService.asignarTecnico(id, tecnicoId, coordinadorId);
            return ResponseEntity.ok(ApiResponseDto.ok("Ticket asignado", t));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/iniciar")
    public ResponseEntity<ApiResponseDto<Ticket>> iniciar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        try {
            Long tecnicoId = Long.valueOf(body.get("tecnicoId").toString());
            Ticket t = ticketService.iniciarAtencion(id, tecnicoId);
            return ResponseEntity.ok(ApiResponseDto.ok("Atención iniciada", t));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/cerrar")
    public ResponseEntity<ApiResponseDto<Ticket>> cerrar(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        try {
            String solucion      = (String) body.get("solucion");
            String observaciones = (String) body.get("observaciones");
            Long usuarioId       = Long.valueOf(body.get("usuarioId").toString());
            Ticket t = ticketService.cerrarTicket(id, solucion, observaciones, usuarioId);
            return ResponseEntity.ok(ApiResponseDto.ok("Ticket cerrado exitosamente", t));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/editar")
    public ResponseEntity<ApiResponseDto<Ticket>> editar(
        @PathVariable Long id,
        @RequestBody Map<String, Object> body) {
    try {
       String titulo = (String) body.get("titulo");
       String descripcion = (String) body.get("descripcion");
       String tipo = (String) body.get("tipo");
       String prioridad = (String) body.get("prioridad");
       String estado = (String) body.get("estado");
       String observaciones = (String) body.get("observaciones");

        Ticket ticket = ticketService.editarTicket(
        id,
        titulo,
        descripcion,
        tipo,
        Ticket.Prioridad.valueOf(prioridad),
        Ticket.EstadoTicket.valueOf(estado),
        observaciones
);

        return ResponseEntity.ok(ApiResponseDto.ok("Ticket actualizado correctamente", ticket));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
    }
}

    @GetMapping("/tecnico/{tecnicoId}")
    public ResponseEntity<ApiResponseDto<List<Ticket>>> porTecnico(@PathVariable Long tecnicoId) {
        return ResponseEntity.ok(ApiResponseDto.ok(ticketService.listarPorTecnico(tecnicoId)));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponseDto<List<Ticket>>> porUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(ApiResponseDto.ok(ticketService.listarPorUsuario(usuarioId)));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<String>> eliminar(@PathVariable Long id) {
    try {
        ticketService.eliminarTicket(id);
        return ResponseEntity.ok(ApiResponseDto.ok("Ticket enviado a eliminados"));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
    }
}
}
