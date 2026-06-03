package com.csjl.soporte.controller;

import com.csjl.soporte.dto.ApiResponseDto;
import com.csjl.soporte.model.Incidencia;
import com.csjl.soporte.repository.IncidenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaRepository incidenciaRepository;

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<Incidencia>>> listar() {
        return ResponseEntity.ok(ApiResponseDto.ok(
            incidenciaRepository.findAllByOrderByCreadoEnDesc()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Incidencia>> obtener(@PathVariable Long id) {
        return incidenciaRepository.findById(id)
                .map(i -> ResponseEntity.ok(ApiResponseDto.ok(i)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ApiResponseDto<List<Incidencia>>> porUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(ApiResponseDto.ok(
            incidenciaRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId)));
    }
}
