package com.csjl.soporte.controller;

import com.csjl.soporte.dto.ApiResponseDto;
import com.csjl.soporte.model.Repuesto;
import com.csjl.soporte.model.RepuestoTicket;
import com.csjl.soporte.model.Ticket;
import com.csjl.soporte.repository.RepuestoRepository;
import com.csjl.soporte.repository.RepuestoTicketRepository;
import com.csjl.soporte.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repuestos")
@RequiredArgsConstructor
public class RepuestoController {

    private final RepuestoRepository repuestoRepository;
    private final RepuestoTicketRepository repuestoTicketRepository;
    private final TicketRepository ticketRepository;

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<Repuesto>>> listar() {
        return ResponseEntity.ok(ApiResponseDto.ok(
            repuestoRepository.findByEstado(Repuesto.EstadoRepuesto.ACTIVO)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Repuesto>> obtener(@PathVariable Long id) {
        return repuestoRepository.findById(id)
                .map(r -> ResponseEntity.ok(ApiResponseDto.ok(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<Repuesto>> crear(@RequestBody Repuesto repuesto) {
        if (repuestoRepository.existsByCodigo(repuesto.getCodigo())) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error("Código ya existe"));
        }
        return ResponseEntity.ok(ApiResponseDto.ok("Repuesto registrado", repuestoRepository.save(repuesto)));
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<ApiResponseDto<Repuesto>> ajustarStock(
            @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return repuestoRepository.findById(id).map(r -> {
            int cantidad = body.getOrDefault("cantidad", 0);
            r.setStock(r.getStock() + cantidad);
            return ResponseEntity.ok(ApiResponseDto.ok("Stock actualizado", repuestoRepository.save(r)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/ticket/{ticketId}")
    public ResponseEntity<ApiResponseDto<RepuestoTicket>> asociarATicket(
            @PathVariable Long ticketId, @RequestBody Map<String, Object> body) {
        try {
            Ticket ticket = ticketRepository.findById(ticketId)
                    .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
            Repuesto repuesto = repuestoRepository.findById(
                    Long.valueOf(body.get("repuestoId").toString()))
                    .orElseThrow(() -> new RuntimeException("Repuesto no encontrado"));
            int cantidad = Integer.parseInt(body.get("cantidad").toString());

            if (repuesto.getStock() < cantidad) {
                return ResponseEntity.badRequest().body(ApiResponseDto.error("Stock insuficiente"));
            }

            repuesto.setStock(repuesto.getStock() - cantidad);
            repuestoRepository.save(repuesto);

            RepuestoTicket rt = new RepuestoTicket();
            rt.setTicket(ticket);
            rt.setRepuesto(repuesto);
            rt.setCantidad(cantidad);
            rt.setObservacion((String) body.get("observacion"));

            return ResponseEntity.ok(ApiResponseDto.ok("Repuesto asociado", repuestoTicketRepository.save(rt)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
        }
    }

    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<ApiResponseDto<List<RepuestoTicket>>> porTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ApiResponseDto.ok(repuestoTicketRepository.findByTicketId(ticketId)));
    }
}
