package com.csjl.soporte.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tecnicos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Column(length = 100)
    private String especialidad;

    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(name = "tickets_activos")
    private Integer ticketsActivos = 0;
}
