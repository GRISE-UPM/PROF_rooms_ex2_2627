package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    @DisplayName("Camino 1: Sin salas, no admite lista de espera") // 1 -> 2 -> 3 -> 9 -> 12 -> 13
    void camino1_sinSalasDisponiblesSinEsperaDevuelveUnavailable() {
        BookingRequest request = new BookingRequest("REQ-1", "12:00-14:00", 15, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 2: Sin salas, admite lista de espera") // 1 -> 2 -> 3 -> 9 -> 10 -> 11 -> 13
    void camino2_sinSalasDisponiblesConEsperaDevuelveWaitlisted() {
        BookingRequest request = new BookingRequest("REQ-2", "12:00-14:00", 15, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);
        verifyNoInteractions(schedule);
        verify(waitingList).add("REQ-2", "12:00-14:00", 15);
        verifyNoMoreInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 3: Primera sala disponible para reserva") // 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 13
    void camino3_reservaPrimeraSalaDisponible() {
        BookingRequest request = new BookingRequest("REQ-3", "10:00-12:00", 20, false);
        Room room1 = new Room("A-101", 30, true);

        when(schedule.isAvailable("A-101", "10:00-12:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(room1));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A-101", "10:00-12:00");
        verify(schedule).reserve("A-101", "10:00-12:00", "REQ-3");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 4: Primera Sala fuera de servicio, se reserva la siguiente") // 1 -> 2 -> 3 -> 4 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8
    void camino4_saltaSalaFueraDeServicioYReservaSiguiente() {
        BookingRequest request = new BookingRequest("REQ-4", "10:00-12:00", 20, false);
        Room outOfService = new Room("A-101", 50, false);
        Room availableRoom = new Room("A-102", 30, true);
        when(schedule.isAvailable("A-102", "10:00-12:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(outOfService, availableRoom));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule, never()).isAvailable(eq("A-101"), anyString());
        verify(schedule).isAvailable("A-102", "10:00-12:00");
        verify(schedule).reserve("A-102", "10:00-12:00", "REQ-4");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 5: Primera sala con aforo insuficiente, se reserva la siguiente") // 1 -> 2 -> 3 -> 4 -> 5 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 13
    void camino5_saltaSalaSinAforoYReservaSiguiente() {
        BookingRequest request = new BookingRequest("REQ-5", "10:00-12:00", 25, false);
        Room smallRoom = new Room("A-101", 15, true);
        Room bigRoom = new Room("A-102", 40, true);
        when(schedule.isAvailable("A-102", "10:00-12:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(smallRoom, bigRoom));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule, never()).isAvailable(eq("A-101"), anyString());
        verify(schedule).isAvailable("A-102", "10:00-12:00");
        verify(schedule).reserve("A-102", "10:00-12:00", "REQ-5");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 6: Primera sala ocupada durante el periodo, se reserva la siguiente") // 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 13
    void camino6_saltaSalaOcupadaYReservaSiguiente() {
        BookingRequest request = new BookingRequest("REQ-6", "10:00-12:00", 20, false);
        Room busyRoom = new Room("A-101", 30, true);
        Room freeRoom = new Room("A-102", 30, true);
        when(schedule.isAvailable("A-101", "10:00-12:00")).thenReturn(false);
        when(schedule.isAvailable("A-102", "10:00-12:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(busyRoom, freeRoom));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A-101", "10:00-12:00");
        verify(schedule).isAvailable("A-102", "10:00-12:00");
        verify(schedule).reserve("A-102", "10:00-12:00", "REQ-6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Entrada invalida 1: solicitud nula con lista válida lanza NullPointerException")
    void entradaInvalida_solicitudNulaLanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A-101", 20, true));

        assertThrows(NullPointerException.class,
                () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Entrada invalida 2: solicitud con cero asistentes lanza IllegalArgumentException")
    void entradaInvalida_ceroAsistentesLanzaIllegalArgumentException() {
        BookingRequest invalidRequest = new BookingRequest("REQ-INV", "10:00-12:00", 0, true);
        List<Room> rooms = List.of(new Room("A-101", 20, true));

        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(invalidRequest, rooms));

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }
}