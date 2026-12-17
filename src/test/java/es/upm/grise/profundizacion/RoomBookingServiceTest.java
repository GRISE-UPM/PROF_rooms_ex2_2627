package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @Test
    @DisplayName("C1: 1-2-7-9-10 -> lista vacía y sin espera -> UNAVAILABLE")
    void camino1_listaVaciaSinEspera_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("REQ-1", "LUN-10:00", 20, false);
        List<Room> rooms = List.of();
        BookingResult result = service.assignRoom(request, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C2: 1-2-7-8-10 -> lista vacía y admite espera -> WAITLISTED")
    void camino2_listaVaciaConEspera_devuelveWaitlisted() {
        BookingRequest request = new BookingRequest("REQ-2", "MAR-12:00", 15, true);
        List<Room> rooms = List.of();
        BookingResult result = service.assignRoom(request, rooms);
        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("REQ-2", "MAR-12:00", 15);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    @Test
    @DisplayName("C3: 1-2-3-2-7-9-10 -> sala fuera de servicio, sin espera -> UNAVAILABLE")
    void camino3_salaFueraDeServicio_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("REQ-3", "MIE-09:00", 10, false);
        List<Room> rooms = List.of(new Room("A-101", 50, false));
        BookingResult result = service.assignRoom(request, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C4: 1-2-3-4-2-7-9-10 -> sala con aforo insuficiente, sin espera -> UNAVAILABLE")
    void camino4_aforoInsuficiente_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("REQ-4", "JUE-16:00", 40, false);
        List<Room> rooms = List.of(new Room("B-202", 30, true));
        BookingResult result = service.assignRoom(request, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C5: 1-2-3-4-5-2-7-9-10 -> sala válida pero ocupada, sin espera -> UNAVAILABLE")
    void camino5_salaOcupada_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("REQ-5", "VIE-11:00", 25, false);
        List<Room> rooms = List.of(new Room("C-303", 30, true));
        when(schedule.isAvailable("C-303", "VIE-11:00")).thenReturn(false);
        BookingResult result = service.assignRoom(request, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("C-303", "VIE-11:00");
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("C6: 1-2-3-4-5-6-10 -> sala válida y libre -> BOOKED")
    void camino6_salaLibre_devuelveBooked() {
        BookingRequest request = new BookingRequest("REQ-6", "LUN-18:00", 30, true);
        List<Room> rooms = List.of(new Room("D-404", 30, true));
        when(schedule.isAvailable("D-404", "LUN-18:00")).thenReturn(true);
        BookingResult result = service.assignRoom(request, rooms);
        assertEquals(BookingResult.BOOKED, result);
        InOrder inOrder = inOrder(schedule);
        inOrder.verify(schedule).isAvailable("D-404", "LUN-18:00");
        inOrder.verify(schedule).reserve("D-404", "LUN-18:00", "REQ-6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Inválida: solicitud nula con lista válida -> NullPointerException")
    void solicitudNula_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A-101", 50, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Inválida: solicitud con cero asistentes -> IllegalArgumentException")
    void ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest request = new BookingRequest("REQ-8", "MAR-10:00", 0, true);
        List<Room> rooms = List.of(new Room("A-101", 50, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}
