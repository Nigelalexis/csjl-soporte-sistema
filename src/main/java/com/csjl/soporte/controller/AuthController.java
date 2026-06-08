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
import com.csjl.soporte.model.Rol;
import com.csjl.soporte.repository.RolRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.Map;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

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
    
    @PostMapping("/registro-usuario")
    public ResponseEntity<ApiResponseDto<String>> registrarUsuario(@RequestBody Map<String, Object> body) {
        try {
        String nombres = (String) body.get("nombres");
        String apellidos = (String) body.get("apellidos");
        String email = (String) body.get("email");
        String password = (String) body.get("password");
        String regexPassword = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*._-]).{8,}$";
        if (password == null || !password.matches(regexPassword)) {
        return ResponseEntity.badRequest().body(
        ApiResponseDto.error("La contraseña debe tener mínimo 8 caracteres, una mayúscula, un número y un carácter especial")
        );}
        String telefono = (String) body.get("telefono");
        String area = (String) body.get("area");
        String cargo = (String) body.get("cargo");

        if (usuarioRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(ApiResponseDto.error("El correo ya está registrado"));
        }

        Rol rolUsuario = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new RuntimeException("No existe el rol USUARIO"));

        Usuario usuario = new Usuario();
        usuario.setNombres(nombres);
        usuario.setApellidos(apellidos);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setTelefono(telefono);
        usuario.setArea(area);
        usuario.setCargo(cargo);
        usuario.setActivo(true);
        usuario.setRol(rolUsuario);
        usuario.setCreadoEn(LocalDateTime.now());
        usuario.setActualizadoEn(LocalDateTime.now());

        usuarioRepository.save(usuario);

        return ResponseEntity.ok(ApiResponseDto.ok("Usuario registrado correctamente"));

    } catch (Exception e) {
        return ResponseEntity.badRequest().body(ApiResponseDto.error(e.getMessage()));
    }
}
    @PostMapping("/actualizar-passwords-demo")
        public ResponseEntity<ApiResponseDto<String>> actualizarPasswordsDemo() {

    Usuario admin = usuarioRepository.findByEmail("admin@csjl.gob.pe")
            .orElseThrow(() -> new RuntimeException("Admin no encontrado"));
    admin.setPassword(passwordEncoder.encode("Admin@2026"));
    usuarioRepository.save(admin);

    Usuario coordinador = usuarioRepository.findByEmail("coordinador@csjl.gob.pe")
            .orElseThrow(() -> new RuntimeException("Coordinador no encontrado"));
    coordinador.setPassword(passwordEncoder.encode("Coord@2026"));
    usuarioRepository.save(coordinador);

    Usuario tecnico = usuarioRepository.findByEmail("marco.torres@csjl.gob.pe")
            .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));
    tecnico.setPassword(passwordEncoder.encode("Tecnico@2026"));
    usuarioRepository.save(tecnico);

    return ResponseEntity.ok(ApiResponseDto.ok("Contraseñas actualizadas correctamente"));
}
}
