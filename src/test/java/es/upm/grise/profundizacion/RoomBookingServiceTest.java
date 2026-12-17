package es.upm.grise.profundizacion;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import es.upm.grise.profundizacion.RoomBookingService.BookingRequest;
import es.upm.grise.profundizacion.RoomBookingService.BookingResult;
import es.upm.grise.profundizacion.RoomBookingService.Room;
import es.upm.grise.profundizacion.RoomBookingService.RoomSchedule;
import es.upm.grise.profundizacion.RoomBookingService.WaitingList;

class RoomBookingServiceTest {

    private static final String SLOT = "2026-12-18T10:00";

    private RoomSchedule schedule;
    private WaitingList waitingList;
    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        schedule = mock(RoomSchedule.class);
        waitingList = mock(WaitingList.class);
        service = new RoomBookingService(schedule, waitingList);
    }
    // Camino 1: 1-2-9-11-12 (lista vacía, no admite espera)
    @Test
    void camino1_listaVaciaSinEspera_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R1", SLOT, 10, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 2: 1-2-9-10-12 (lista vacía, admite espera)
    @Test
    void camino2_listaVaciaConEspera_devuelveWaitlisted() {
        BookingRequest request = new BookingRequest("R2", SLOT, 10, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("R2", SLOT, 10);
        verifyNoInteractions(schedule);
    }

    // Camino 3: 1-2-3-4-2-9-11-12 (sala fuera de servicio, no admite espera)
    @Test
    void camino3_salaFueraDeServicio_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R3", SLOT, 10, false);
        Room outOfService = new Room("A1", 50, false);

        BookingResult result = service.assignRoom(request, List.of(outOfService));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 4: 1-2-3-5-6-2-9-11-12 (aforo insuficiente, no admite espera)
    @Test
    void camino4_aforoInsuficiente_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R4", SLOT, 30, false);
        Room small = new Room("A2", 29, true);

        BookingResult result = service.assignRoom(request, List.of(small));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 5: 1-2-3-5-7-2-9-11-12 (sala válida pero ocupada, no admite espera)
    @Test
    void camino5_salaOcupada_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R5", SLOT, 30, false);
        Room busy = new Room("A3", 30, true);
        when(schedule.isAvailable("A3", SLOT)).thenReturn(false);

        BookingResult result = service.assignRoom(request, List.of(busy));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("A3", SLOT);
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verifyNoInteractions(waitingList);
    }

    // Camino 6: 1-2-3-5-7-8-12 (sala válida y libre: se reserva)
    @Test
    void camino6_salaLibre_devuelveBooked() {
        BookingRequest request = new BookingRequest("R6", SLOT, 30, true);
        Room free = new Room("A4", 30, true);
        when(schedule.isAvailable("A4", SLOT)).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(free));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A4", SLOT);
        verify(schedule).reserve("A4", SLOT, "R6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    void solicitudNulaConListaValida_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A1", 50, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest request = new BookingRequest("R7", SLOT, 0, true);
        List<Room> rooms = List.of(new Room("A1", 50, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}