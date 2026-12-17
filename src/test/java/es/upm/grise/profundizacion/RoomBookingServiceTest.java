package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoomBookingServiceTest {

    private RoomSchedule schedule;
    private WaitingList waitingList;
    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        schedule = mock(RoomSchedule.class);
        waitingList = mock(WaitingList.class);
        service = new RoomBookingService(schedule, waitingList);
    }

    // Caminos básicos encontrados:
    @Test
    @DisplayName("P1: 1-2-7-9 -> lista vacía, no admite espera -> UNAVAILABLE")
    void p1_listaVacia_noAdmiteEspera_unavailable() {
        BookingRequest request = new BookingRequest("R1", "JUEVES-17", 20, false);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("P2: 1-2-7-8-9 -> lista vacía, admite espera -> WAITLISTED")
    void p2_listaVacia_admiteEspera_waitlisted() {
        BookingRequest request = new BookingRequest("R2", "JUEVES-17", 20, true);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("R2", "JUEVES-17", 20);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    @Test
    @DisplayName("P3: 1-2-3-2-7-9 -> sala fuera de servicio, no admite espera -> UNAVAILABLE")
    void p3_salaFueraDeServicio_noAdmiteEspera_unavailable() {
        BookingRequest request = new BookingRequest("R3", "JUEVES-17", 20, false);
        List<Room> rooms = List.of(new Room("A1", 50, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("P4: 1-2-3-4-2-7-9 -> aforo insuficiente, no admite espera -> UNAVAILABLE")
    void p4_aforoInsuficiente_noAdmiteEspera_unavailable() {
        BookingRequest request = new BookingRequest("R4", "JUEVES-17", 20, false);
        List<Room> rooms = List.of(new Room("A2", 10, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("P5: 1-2-3-4-5-2-7-9 -> sala ocupada, no admite espera -> UNAVAILABLE")
    void p5_salaOcupada_noAdmiteEspera_unavailable() {
        BookingRequest request = new BookingRequest("R5", "JUEVES-17", 20, false);
        List<Room> rooms = List.of(new Room("A3", 50, true));
        when(schedule.isAvailable("A3", "JUEVES-17")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("A3", "JUEVES-17");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("P6: 1-2-3-4-5-6-9 -> sala válida y libre -> BOOKED")
    void p6_salaValidaYLibre_booked() {
        BookingRequest request = new BookingRequest("R6", "JUEVES-17", 20, false);
        List<Room> rooms = List.of(new Room("A4", 50, true));
        when(schedule.isAvailable("A4", "JUEVES-17")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A4", "JUEVES-17");
        verify(schedule).reserve("A4", "JUEVES-17", "R6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Entradas inválidas
    @Test
    @DisplayName("Solicitud nula con lista válida")
    void solicitudNula_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A5", 50, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Solicitud con cero asistentes")
    void ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest request = new BookingRequest("R7", "JUEVES-17", 0, true);
        List<Room> rooms = List.of(new Room("A6", 50, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}
