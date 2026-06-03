package com.csjl.soporte.repository;

import com.csjl.soporte.model.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas de integración para TicketRepository con H2.
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("TicketRepository - Pruebas de Persistencia")
class TicketRepositoryTest {

    @Autowired TicketRepository   ticketRepo;
    @Autowired IncidenciaRepository incidenciaRepo;
    @Autowired UsuarioRepository  usuarioRepo;
    @Autowired RolRepository      rolRepo;

    private Ticket ticketGuardado;

    @BeforeEach
    void setUp() {
        Rol rol = rolRepo.save(Rol.builder().nombre("USUARIO_REP").descripcion("Test").build());
        Usuario u = usuarioRepo.save(Usuario.builder()
                .nombres("Test").apellidos("Repo").email("repo@test.com")
                .password("enc").activo(true).rol(rol).build());

        Incidencia inc = new Incidencia();
        inc.setTitulo("Falla de prueba"); inc.setDescripcion("Test desc");
        inc.setTipo(Incidencia.TipoIncidencia.HARDWARE);
        inc.setPrioridad(Incidencia.Prioridad.MEDIA);
        inc.setEstado(Incidencia.EstadoIncidencia.PENDIENTE);
        inc.setUsuario(u);
        inc = incidenciaRepo.save(inc);

        Ticket t = new Ticket();
        t.setNumeroTicket("TK-TEST-001");
        t.setIncidencia(inc);
        t.setEstado(Ticket.EstadoTicket.PENDIENTE);
        t.setPrioridad(Ticket.Prioridad.MEDIA);
        ticketGuardado = ticketRepo.save(t);
    }

    // RT-01
    @Test
    @DisplayName("RT-01: Buscar ticket por número retorna resultado correcto")
    void findByNumeroTicket_debeRetornarTicket() {
        Optional<Ticket> found = ticketRepo.findByNumeroTicket("TK-TEST-001");
        assertThat(found).isPresent();
        assertThat(found.get().getEstado()).isEqualTo(Ticket.EstadoTicket.PENDIENTE);
    }

    // RT-02
    @Test
    @DisplayName("RT-02: Número de ticket inexistente retorna vacío")
    void findByNumeroTicket_inexistente_retornaVacio() {
        Optional<Ticket> found = ticketRepo.findByNumeroTicket("TK-NULO-999");
        assertThat(found).isEmpty();
    }

    // RT-03
    @Test
    @DisplayName("RT-03: countByEstado retorna conteo correcto")
    void countByEstado_debeRetornarNumeroCorrectoDeTickets() {
        long pendientes = ticketRepo.countByEstado(Ticket.EstadoTicket.PENDIENTE);
        assertThat(pendientes).isGreaterThanOrEqualTo(1L);
    }

    // RT-04
    @Test
    @DisplayName("RT-04: findByEstado retorna lista de tickets con ese estado")
    void findByEstado_debeRetornarListaFiltrada() {
        var lista = ticketRepo.findByEstadoOrderByCreadoEnDesc(Ticket.EstadoTicket.PENDIENTE);
        assertThat(lista).isNotEmpty();
        assertThat(lista).allMatch(t -> t.getEstado() == Ticket.EstadoTicket.PENDIENTE);
    }
}
