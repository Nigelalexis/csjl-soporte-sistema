package com.csjl.soporte.controller;

import com.csjl.soporte.dto.ApiResponseDto;
import com.csjl.soporte.model.*;
import com.csjl.soporte.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final TecnicoRepository tecnicoRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<Usuario>>> listar() {
        return ResponseEntity.ok(ApiResponseDto.ok(usuarioRepository.findByActivoTrue()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Usuario>> obtener(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(u -> ResponseEntity.ok(ApiResponseDto.ok(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<Usuario>> crear(@RequestBody Map<String, Object> body) {
        try {
            String email = (String) body.get("email");
            if (usuarioRepository.existsByEmail(email)) {
                return ResponseEntity.badRequest().body(ApiResponseDto.error("Email ya registrado"));
            }

            Rol rol = rolRepository.findById(Long.valueOf(body.get("rolId").toString()))
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

            Usuario u = new Usuario();
            u.setNombres((String) body.get("nombres"));
            u.setApellidos((String) body.get("apellidos"));
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode((String) body.get("password")));
            u.setTelefono((String) body.get("telefono"));
            u.setArea((String) body.get("area"));
            u.setCargo((String) body.get("cargo"));
            u.setRol(rol);
            u = usuarioRepository.save(u);

            // Si es técnico, crear registro en tabla tecnicos
            if (rol.getNombre().equals("TECNICO")) {
                Tecnico t = new Tecnico();
                t.setUsuario(u);
                t.setEspecialidad((String) body.getOrDefault("especialidad", "General"));
                tecnicoRepository.save(t);
            }

            return ResponseEntity.ok(ApiResponseDto.ok("Usuario creado", u));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Usuario>> actualizar(
            @PathVariable Long id, @RequestBody Map<String, Object> body) {
        return usuarioRepository.findById(id).map(u -> {
            if (body.containsKey("nombres"))    u.setNombres((String) body.get("nombres"));
            if (body.containsKey("apellidos"))  u.setApellidos((String) body.get("apellidos"));
            if (body.containsKey("telefono"))   u.setTelefono((String) body.get("telefono"));
            if (body.containsKey("area"))       u.setArea((String) body.get("area"));
            if (body.containsKey("cargo"))      u.setCargo((String) body.get("cargo"));
            usuarioRepository.save(u);
            return ResponseEntity.ok(ApiResponseDto.ok("Usuario actualizado", u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<String>> desactivar(@PathVariable Long id) {
        return usuarioRepository.findById(id).map(u -> {
            u.setActivo(false);
            usuarioRepository.save(u);
            return ResponseEntity.ok(ApiResponseDto.ok("Usuario desactivado", "OK"));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tecnicos")
    public ResponseEntity<ApiResponseDto<List<Tecnico>>> listarTecnicos() {
        return ResponseEntity.ok(ApiResponseDto.ok(tecnicoRepository.findAll()));
    }
}
