package com.csjl.soporte.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "equipos_tecnologicos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EquipoTecnologico {

    public enum TipoEquipo { COMPUTADORA, IMPRESORA, SERVIDOR, RED, OTRO }
    public enum EstadoEquipo { OPERATIVO, EN_REPARACION, BAJA, STANDBY }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEquipo tipo;

    @Column(length = 80)
    private String marca;

    @Column(length = 80)
    private String modelo;

    @Column(name = "numero_serie", length = 100)
    private String numeroSerie;

    @Column(length = 100)
    private String area;

    @Column(length = 200)
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEquipo estado = EstadoEquipo.OPERATIVO;

    @Column(name = "fecha_adquisicion")
    private LocalDate fechaAdquisicion;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "creado_en")
    private LocalDateTime creadoEn = LocalDateTime.now();
}
