package com.csjl.soporte.service;

import com.csjl.soporte.model.*;
import com.csjl.soporte.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para TicketService.
 * Cubre la lógica de negocio principal del módulo de tickets.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TicketService - Pruebas Unitarias")
class TicketServiceTest {

    @Mock TicketRepository           ticketRepo;
    @Mock IncidenciaRepository       incidenciaRepo;
    @Mock TecnicoRepository          tecnicoRepo;
    @Mock HistorialAtencionRepository historialRepo;
    @Mock UsuarioRepository          usuarioRepo;

    @InjectMocks TicketService service;

    private Usuario usuarioEjemplo;
    private Tecnico tecnicoEjemplo;
    private Incidencia incidenciaEjemplo;
    private Ticket ticketEjemplo;

    @BeforeEach
    void setUp() {
        Rol rolUsuario = Rol.builder().id(4L).nombre("USUARIO").build();
        usuarioEjemplo = Usuario.builder()
                .id(1L).nombres("Elena").apellidos("Vargas")
                .email("elena@csjl.gob.pe").rol(rolUsuario).activo(true).build();

        Rol rolTecnico = Rol.builder().id(3L).nombre("TECNICO").build();
        Usuario tecUsuario = Usuario.builder()
                .id(3L).nombres("Marco").apellidos("Torres")
                .email("marco@csjl.gob.pe").rol(rolTecnico).activo(true).build();
        tecnicoEjemplo = Tecnico.builder()
                .id(1L).usuario(tecUsuario).especialidad("Hardware").disponible(true).build();

        incidenciaEjemplo = new Incidencia();
        incidenciaEjemplo.setId(1L);
        incidenciaEjemplo.setTitulo("PC no enciende");
        incidenciaEjemplo.setDescripcion("La PC de Sala Penal no arranca");
        incidenciaEjemplo.setTipo(Incidencia.TipoIncidencia.HARDWARE);
        incidenciaEjemplo.setPrioridad(Incidencia.Prioridad.ALTA);
        incidenciaEjemplo.setEstado(Incidencia.EstadoIncidencia.PENDIENTE);
        incidenciaEjemplo.setUsuario(usuarioEjemplo);

        ticketEjemplo = new Ticket();
        ticketEjemplo.setId(1L);
        ticketEjemplo.setNumeroTicket("TK-2026-001");
        ticketEjemplo.setIncidencia(incidenciaEjemplo);
        ticketEjemplo.setEstado(Ticket.EstadoTicket.PENDIENTE);
        ticketEjemplo.setPrioridad(Ticket.Prioridad.ALTA);
    }

    // ============================================================
    // TC-01: Creación de ticket con incidencia
    // ============================================================
    @Test
    @DisplayName("TC-01: Crear incidencia y ticket correctamente")
    void crearIncidenciaConTicket_debeCrearTicketConNumero() {
        // Arrange
        when(usuarioRepo.findById(1L)).thenReturn(Optional.of(usuarioEjemplo));
        when(incidenciaRepo.save(any())).thenReturn(incidenciaEjemplo);
        when(ticketRepo.count()).thenReturn(0L);
        when(ticketRepo.save(any())).thenReturn(ticketEjemplo);
        when(historialRepo.save(any())).thenReturn(new HistorialAtencion());

        // Act
        Ticket resultado = service.crearIncidenciaConTicket(
                "PC no enciende", "No arranca desde hoy",
                Incidencia.TipoIncidencia.HARDWARE,
                Incidencia.Prioridad.ALTA,
                1L, null
        );

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNumeroTicket()).isNotBlank();
        verify(incidenciaRepo, times(1)).save(any(Incidencia.class));
        verify(ticketRepo,    times(1)).save(any(Ticket.class));
        verify(historialRepo, times(1)).save(any(HistorialAtencion.class));
    }

    // ============================================================
    // TC-02: Creación falla si usuario no existe
    // ============================================================
    @Test
    @DisplayName("TC-02: Crear ticket lanza excepción si usuario no existe")
    void crearIncidenciaConTicket_usuarioNoExiste_lanzaExcepcion() {
        when(usuarioRepo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            service.crearIncidenciaConTicket("Titulo", "Desc",
                    Incidencia.TipoIncidencia.SOFTWARE, Incidencia.Prioridad.MEDIA,
                    999L, null)
        ).isInstanceOf(RuntimeException.class)
         .hasMessageContaining("Usuario no encontrado");
    }

    // ============================================================
    // TC-03: Asignación de técnico a ticket
    // ============================================================
    @Test
    @DisplayName("TC-03: Asignar técnico cambia estado a ASIGNADO")
    void asignarTecnico_debeActualizarEstadoYGuardar() {
        Rol rolCoord = Rol.builder().id(2L).nombre("COORDINADOR").build();
        Usuario coordinador = Usuario.builder().id(2L).nombres("Carlos").apellidos("Mendoza")
                .email("coord@csjl.gob.pe").rol(rolCoord).activo(true).build();

        when(ticketRepo.findById(1L)).thenReturn(Optional.of(ticketEjemplo));
        when(tecnicoRepo.findById(1L)).thenReturn(Optional.of(tecnicoEjemplo));
        when(usuarioRepo.findById(2L)).thenReturn(Optional.of(coordinador));
        when(ticketRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(incidenciaRepo.save(any())).thenReturn(incidenciaEjemplo);
        when(historialRepo.save(any())).thenReturn(new HistorialAtencion());

        Ticket resultado = service.asignarTecnico(1L, 1L, 2L);

        assertThat(resultado.getEstado()).isEqualTo(Ticket.EstadoTicket.ASIGNADO);
        assertThat(resultado.getTecnico()).isEqualTo(tecnicoEjemplo);
        assertThat(resultado.getFechaAsignacion()).isNotNull();
    }

    // ============================================================
    // TC-04: No se puede asignar ticket que no existe
    // ============================================================
    @Test
    @DisplayName("TC-04: Asignar ticket inexistente lanza excepción")
    void asignarTecnico_ticketNoExiste_lanzaExcepcion() {
        when(ticketRepo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.asignarTecnico(999L, 1L, 2L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Ticket no encontrado");
    }

    // ============================================================
    // TC-05: Iniciar atención del ticket
    // ============================================================
    @Test
    @DisplayName("TC-05: Iniciar atención cambia estado a EN_PROCESO")
    void iniciarAtencion_debeCambiarEstadoAEnProceso() {
        ticketEjemplo.setEstado(Ticket.EstadoTicket.ASIGNADO);
        when(ticketRepo.findById(1L)).thenReturn(Optional.of(ticketEjemplo));
        when(usuarioRepo.findById(3L)).thenReturn(Optional.of(tecnicoEjemplo.getUsuario()));
        when(ticketRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(incidenciaRepo.save(any())).thenReturn(incidenciaEjemplo);
        when(historialRepo.save(any())).thenReturn(new HistorialAtencion());

        Ticket resultado = service.iniciarAtencion(1L, 3L);

        assertThat(resultado.getEstado()).isEqualTo(Ticket.EstadoTicket.EN_PROCESO);
        assertThat(resultado.getFechaAtencion()).isNotNull();
    }

    // ============================================================
    // TC-06: Cierre de ticket con solución
    // ============================================================
    @Test
    @DisplayName("TC-06: Cerrar ticket guarda solución y fecha de cierre")
    void cerrarTicket_debeGuardarSolucionYFechaCierre() {
        ticketEjemplo.setEstado(Ticket.EstadoTicket.EN_PROCESO);
        when(ticketRepo.findById(1L)).thenReturn(Optional.of(ticketEjemplo));
        when(usuarioRepo.findById(3L)).thenReturn(Optional.of(tecnicoEjemplo.getUsuario()));
        when(ticketRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(incidenciaRepo.save(any())).thenReturn(incidenciaEjemplo);
        when(historialRepo.save(any())).thenReturn(new HistorialAtencion());

        String solucion = "Se reemplazó fuente de poder defectuosa";
        Ticket resultado = service.cerrarTicket(1L, solucion, "Sin observaciones adicionales", 3L);

        assertThat(resultado.getEstado()).isEqualTo(Ticket.EstadoTicket.CERRADO);
        assertThat(resultado.getSolucionAplicada()).isEqualTo(solucion);
        assertThat(resultado.getFechaCierre()).isNotNull();
    }

    // ============================================================
    // TC-07: Estadísticas del dashboard
    // ============================================================
    @Test
    @DisplayName("TC-07: Estadísticas retorna mapa con todos los estados")
    void obtenerEstadisticas_debeRetornarMapaCompleto() {
        when(ticketRepo.countByEstado(Ticket.EstadoTicket.PENDIENTE)).thenReturn(3L);
        when(ticketRepo.countByEstado(Ticket.EstadoTicket.ASIGNADO)).thenReturn(2L);
        when(ticketRepo.countByEstado(Ticket.EstadoTicket.EN_PROCESO)).thenReturn(1L);
        when(ticketRepo.countByEstado(Ticket.EstadoTicket.RESUELTO)).thenReturn(4L);
        when(ticketRepo.countByEstado(Ticket.EstadoTicket.CERRADO)).thenReturn(10L);
        when(ticketRepo.count()).thenReturn(20L);

        var stats = service.obtenerEstadisticas();

        assertThat(stats).containsKeys("pendientes","asignados","enProceso","resueltos","cerrados","total");
        assertThat(stats.get("pendientes")).isEqualTo(3L);
        assertThat(stats.get("total")).isEqualTo(20L);
    }

    // ============================================================
    // TC-08: Listar tickets por técnico
    // ============================================================
    @Test
    @DisplayName("TC-08: Listar tickets por técnico retorna lista correcta")
    void listarPorTecnico_debeRetornarTicketsDelTecnico() {
        when(ticketRepo.findByTecnicoIdOrderByCreadoEnDesc(1L))
                .thenReturn(List.of(ticketEjemplo));

        var lista = service.listarPorTecnico(1L);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).getNumeroTicket()).isEqualTo("TK-2026-001");
    }
}
