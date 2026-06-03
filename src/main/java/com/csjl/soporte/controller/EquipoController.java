package com.csjl.soporte.controller;

import com.csjl.soporte.dto.ApiResponseDto;
import com.csjl.soporte.model.EquipoTecnologico;
import com.csjl.soporte.repository.EquipoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
public class EquipoController {

    private final EquipoRepository equipoRepository;

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<EquipoTecnologico>>> listar() {
        return ResponseEntity.ok(ApiResponseDto.ok(equipoRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<EquipoTecnologico>> obtener(@PathVariable Long id) {
        return equipoRepository.findById(id)
                .map(e -> ResponseEntity.ok(ApiResponseDto.ok(e)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<EquipoTecnologico>> crear(@RequestBody EquipoTecnologico equipo) {
        if (equipoRepository.findByCodigo(equipo.getCodigo()).isPresent()) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error("Código de equipo ya existe"));
        }
        return ResponseEntity.ok(ApiResponseDto.ok("Equipo registrado", equipoRepository.save(equipo)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<EquipoTecnologico>> actualizar(
            @PathVariable Long id, @RequestBody EquipoTecnologico datos) {
        return equipoRepository.findById(id).map(e -> {
            e.setNombre(datos.getNombre());
            e.setMarca(datos.getMarca());
            e.setModelo(datos.getModelo());
            e.setArea(datos.getArea());
            e.setUbicacion(datos.getUbicacion());
            e.setEstado(datos.getEstado());
            return ResponseEntity.ok(ApiResponseDto.ok("Equipo actualizado", equipoRepository.save(e)));
        }).orElse(ResponseEntity.notFound().build());
    }
}
