package es.upm.grise.profundizacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import es.upm.grise.profundizacion.RoomBookingService.*;

class RoomBookingServiceTest {

    private static final String FRANJA = "2026-12-18 10:00-12:00";

    // Solo se simulan los dos colaboradores. BookingRequest y Room son datos y se usan instancias reales.
    private RoomSchedule schedule;
    private WaitingList waitingList;
    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        schedule = mock(RoomSchedule.class);
        waitingList = mock(WaitingList.class);
        service = new RoomBookingService(schedule, waitingList);
    }

    // ---------- Caminos básicos ----------

    @Test
    @DisplayName("C1 [1-2-9-11-12]: sin salas y sin espera -> UNAVAILABLE")
    void c1_listaVaciaSinEspera_unavailable() {
        BookingRequest request = new BookingRequest("R1", FRANJA, 20, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C2 [1-2-9-10-12]: sin salas y con espera -> WAITLISTED")
    void c2_listaVaciaConEspera_waitlisted() {
        BookingRequest request = new BookingRequest("R2", FRANJA, 20, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("R2", FRANJA, 20);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    @Test
    @DisplayName("C3 [1-2-3-5-7-8-12]: sala adecuada y libre -> BOOKED")
    void c3_salaLibre_booked() {
        // Aforo igual al número de asistentes: es el valor límite que todavía se acepta.
        // La solicitud admite espera para comprobar que, si hay reserva, no se usa la lista.
        BookingRequest request = new BookingRequest("R3", FRANJA, 20, true);
        Room room = new Room("A1", 20, true);
        when(schedule.isAvailable("A1", FRANJA)).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.BOOKED, result);
        InOrder order = inOrder(schedule);
        order.verify(schedule).isAvailable("A1", FRANJA);
        order.verify(schedule).reserve("A1", FRANJA, "R3");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("C4 [1-2-3-4-2-9-11-12]: sala fuera de servicio -> UNAVAILABLE")
    void c4_salaFueraDeServicio_unavailable() {
        BookingRequest request = new BookingRequest("R4", FRANJA, 20, false);
        Room room = new Room("A1", 50, false);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C5 [1-2-3-5-6-2-9-11-12]: sala con aforo insuficiente -> UNAVAILABLE")
    void c5_aforoInsuficiente_unavailable() {
        // Falta una sola plaza: es el valor límite que ya se rechaza.
        BookingRequest request = new BookingRequest("R5", FRANJA, 20, false);
        Room room = new Room("A1", 19, true);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C6 [1-2-3-5-7-2-9-11-12]: sala adecuada pero ocupada -> UNAVAILABLE")
    void c6_salaOcupada_unavailable() {
        BookingRequest request = new BookingRequest("R6", FRANJA, 20, false);
        Room room = new Room("A1", 50, true);
        when(schedule.isAvailable("A1", FRANJA)).thenReturn(false);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("A1", FRANJA);
        verifyNoMoreInteractions(schedule); // se consulta la agenda, pero no se reserva
        verifyNoInteractions(waitingList);
    }

    // ---------- Entradas inválidas ----------

    @Test
    @DisplayName("Inválida 1: solicitud nula con lista válida -> NullPointerException")
    void solicitudNula_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A1", 50, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Inválida 2: cero asistentes -> IllegalArgumentException")
    void ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest request = new BookingRequest("R8", FRANJA, 0, true);
        List<Room> rooms = List.of(new Room("A1", 50, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}
