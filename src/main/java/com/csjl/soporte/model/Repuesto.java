package com.csjl.soporte.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "repuestos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Repuesto {

    public enum EstadoRepuesto { ACTIVO, INACTIVO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 1;

    @Column(length = 30)
    private String unidad = "UNIDAD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoRepuesto estado = EstadoRepuesto.ACTIVO;

    @Column(name = "creado_en")
    private LocalDateTime creadoEn = LocalDateTime.now();
}
