package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomBookingServiceTest {

    @Mock
    private RoomSchedule schedule;

    @Mock
    private WaitingList waitingList;

    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        service = new RoomBookingService(schedule, waitingList);
    }


    // Camino 1
    @Test
    void testCamino1_listaVaciaSinListaEspera_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("REQ-1", "10:00-12:00", 10, false);
        List<Room> rooms = Collections.emptyList();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 2
    @Test
    void testCamino2() {
        BookingRequest request = new BookingRequest("REQ-2", "10:00-12:00", 10, true);
        List<Room> rooms = Collections.emptyList();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("REQ-2", "10:00-12:00", 10);
        verifyNoInteractions(schedule);
    }

    // Camino 3
    @Test
    void testCamino3() {
        BookingRequest request = new BookingRequest("REQ-3", "10:00-12:00", 10, false);
        List<Room> rooms = List.of(new Room("R1", 20, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 4
    @Test
    void testCamino4() {
        BookingRequest request = new BookingRequest("REQ-4", "10:00-12:00", 25, false);
        List<Room> rooms = List.of(new Room("R1", 20, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 5
    @Test
    void testCamino5() {
        BookingRequest request = new BookingRequest("REQ-5", "10:00-12:00", 15, false);
        List<Room> rooms = List.of(new Room("R1", 20, true));
        when(schedule.isAvailable("R1", "10:00-12:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("R1", "10:00-12:00");
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verifyNoInteractions(waitingList);
    }

    // Camino 6
    @Test
    void testCamino6() {
        BookingRequest request = new BookingRequest("REQ-6", "10:00-12:00", 15, false);
        List<Room> rooms = List.of(new Room("R1", 20, true));
        when(schedule.isAvailable("R1", "10:00-12:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("R1", "10:00-12:00");
        verify(schedule).reserve("R1", "10:00-12:00", "REQ-6");
        verifyNoInteractions(waitingList);
    }

    // ENTRADAS INVALIDAS

    @Test
    void testSolicitudNula() {
        List<Room> rooms = List.of(new Room("R1", 20, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void testceroAsistentes() {
        BookingRequest request = new BookingRequest("REQ-INV", "10:00-12:00", 0, true);
        List<Room> rooms = List.of(new Room("R1", 20, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}