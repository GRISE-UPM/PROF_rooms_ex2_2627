package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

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

    //camino c1, 1-2-7-9-10
    @Test
    @DisplayName("camino c1, devuelve UNAVAILABLE")
    void c1_listaVacia_sinEspera_devuelveUnavailable() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 5, false);
        BookingResult result = service.assignRoom(req, List.of());
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    //camino c2, 1-2-7-8-10
    @Test
    @DisplayName("camino c2, devuelve WAITLISTED")
    void c2_listaVacia_conEspera_devuelveWaitlisted() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 5, true);
        BookingResult result = service.assignRoom(req, List.of());
        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("R1", "LUN-10", 5);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    //camino c3, 1-2-3-2-7-9-10
    @Test
    @DisplayName("camino c3, devuelve UNAVAILABLE")
    void c3_salaFueraDeServicio_devuelveUnavailable() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 5, false);
        List<Room> rooms = List.of(new Room("A1", 20, false));
        BookingResult result = service.assignRoom(req, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    //camino c4, 1-2-3-4-2-7-9-10
    @Test
    @DisplayName("camino c4, devuelve UNAVAILABLE")
    void c4_aforoInsuficiente_devuelveUnavailable() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 30, false);
        List<Room> rooms = List.of(new Room("A1", 20, true));
        BookingResult result = service.assignRoom(req, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    //camino c5, 1-2-3-4-5-6-10
    @Test
    @DisplayName("camino c5, devuelve BOOKED")
    void c5_salaLibre_devuelveBooked() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 5, false);
        List<Room> rooms = List.of(new Room("A1", 20, true));
        when(schedule.isAvailable("A1", "LUN-10")).thenReturn(true);
        BookingResult result = service.assignRoom(req, rooms);
        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A1", "LUN-10");
        verify(schedule).reserve("A1", "LUN-10", "R1");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    //camino c6, 1-2-3-4-5-2-7-9-10
    @Test
    @DisplayName("camino c6, devuelve UNAVAILABLE")
    void c6_salaOcupada_devuelveUnavailable() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 5, false);
        List<Room> rooms = List.of(new Room("A1", 20, true));
        when(schedule.isAvailable("A1", "LUN-10")).thenReturn(false);
        BookingResult result = service.assignRoom(req, rooms);
        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("A1", "LUN-10");
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    //invalido 1, solicitud nula con lista válida
    @Test
    @DisplayName("entrada invalida: solicitud nula con lista válida lanza NullPointerException")
    void invalida_solicitudNula_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A1", 20, true));
        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    //invalido 2, cero asistentes con los demás datos válidos
    @Test
    @DisplayName("entrada invalida: cero asistentes con datos válidos lanza IllegalArgumentException")
    void invalida_ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest req = new BookingRequest("R1", "LUN-10", 0, true);
        List<Room> rooms = List.of(new Room("A1", 20, true));
        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(req, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

}


