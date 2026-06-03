package com.csjl.soporte.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginRequestDto {
    private String email;
    private String password;
}
