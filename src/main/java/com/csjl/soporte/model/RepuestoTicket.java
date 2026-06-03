package com.csjl.soporte.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "repuestos_ticket")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RepuestoTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "repuesto_id", nullable = false)
    private Repuesto repuesto;

    @Column(nullable = false)
    private Integer cantidad = 1;

    @Column(length = 300)
    private String observacion;

    @Column(name = "creado_en")
    private LocalDateTime creadoEn = LocalDateTime.now();
}
