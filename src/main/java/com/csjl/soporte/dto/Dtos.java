package com.csjl.soporte.dto;

import lombok.*;

// DTO de Login
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class LoginRequest {
    private String email;
    private String password;
}

// DTO de respuesta de autenticación
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class AuthResponse {
    private String token;
    private String email;
    private String nombreCompleto;
    private String rol;
}

// DTO para crear/actualizar usuario
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class UsuarioRequest {
    private String nombres;
    private String apellidos;
    private String email;
    private String password;
    private String telefono;
    private String area;
    private String cargo;
    private Long rolId;
}

// DTO para crear incidencia
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class IncidenciaRequest {
    private String titulo;
    private String descripcion;
    private String tipo;
    private String prioridad;
    private Long equipoId;
}

// DTO para asignar ticket
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class AsignarTicketRequest {
    private Long tecnicoId;
}

// DTO para actualizar estado del ticket
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class ActualizarTicketRequest {
    private String estado;
    private String solucionAplicada;
    private String observaciones;
}

// DTO genérico de respuesta
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
