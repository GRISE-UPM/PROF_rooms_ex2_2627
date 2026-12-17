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

    private RoomSchedule schedule;
    private WaitingList waitingList;
    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        schedule = mock(RoomSchedule.class);
        waitingList = mock(WaitingList.class);
        service = new RoomBookingService(schedule, waitingList);
    }

    // Camino 1
    @Test
    void camino1_sinSalasYSinEspera_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R1", "L-10", 20, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 2
    @Test
    void camino2_sinSalasYConEspera_devuelveWaitlisteado() {
        BookingRequest request = new BookingRequest("R1", "L-10", 20, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("R1", "L-10", 20);
        verifyNoInteractions(schedule);
    }

    // Camino 3
    @Test
    void camino3_salaFueraDeServicio_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R1", "L-10", 20, false);
        Room room = new Room("A1", 30, false);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 4
    @Test
    void camino4_aforoInsuficiente_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R1", "L-10", 20, false);
        Room room = new Room("A1", 10, true);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 5
    @Test
    void camino5_salaOcupada_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R1", "L-10", 20, false);
        Room room = new Room("A1", 30, true);
        when(schedule.isAvailable("A1", "L-10")).thenReturn(false);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("A1", "L-10");
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verifyNoInteractions(waitingList);
    }

    // Camino 6
    @Test
    void camino6_salaLibre_reserva_devuelveBooked() {
        BookingRequest request = new BookingRequest("R1", "L-10", 20, false);
        Room room = new Room("A1", 30, true);
        when(schedule.isAvailable("A1", "L-10")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A1", "L-10");
        verify(schedule).reserve("A1", "L-10", "R1");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Entrada inválida 1 solicitud nula lista válida
    @Test
    void solicitudNula_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A1", 30, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    // Entrada inválida 2 cero asistentes demás válido
    @Test
    void ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest request = new BookingRequest("R1", "L-10", 0, true);
        List<Room> rooms = List.of(new Room("A1", 30, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}
