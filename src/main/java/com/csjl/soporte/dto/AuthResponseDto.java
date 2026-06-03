package com.csjl.soporte.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponseDto {
    private String token;
    private String email;
    private String nombreCompleto;
    private String rol;
    private Long usuarioId;
}
