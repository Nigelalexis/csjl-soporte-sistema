package com.csjl.soporte.controller;

import com.csjl.soporte.config.JwtUtil;
import com.csjl.soporte.dto.ApiResponseDto;
import com.csjl.soporte.dto.AuthResponseDto;
import com.csjl.soporte.dto.LoginRequestDto;
import com.csjl.soporte.model.Usuario;
import com.csjl.soporte.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> login(@RequestBody LoginRequestDto request) {
        try {
            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                    .orElseThrow();

            AuthResponseDto resp = AuthResponseDto.builder()
                    .token(token)
                    .email(usuario.getEmail())
                    .nombreCompleto(usuario.getNombreCompleto())
                    .rol(usuario.getRol().getNombre())
                    .usuarioId(usuario.getId())
                    .build();

            return ResponseEntity.ok(ApiResponseDto.ok("Login exitoso", resp));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(ApiResponseDto.error("Credenciales inválidas"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponseDto.error("Error interno: " + e.getMessage()));
        }
    }
}
