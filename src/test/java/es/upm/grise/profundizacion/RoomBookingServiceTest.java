package es.upm.grise.profundizacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import es.upm.grise.profundizacion.RoomBookingService.*;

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

    // CAMINO P1: 1 -> 2 -> 3 -> 9 -> 12
    // Lista vacía y no acepta lista de espera.
    // Resultado esperado: UNAVAILABLE

    @Test
    void testP1_EmptyRoomsWithoutWaitingList() {

        BookingRequest request =
                new BookingRequest("R1", "09:00", 10, false);

        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);

        verifyNoInteractions(schedule, waitingList);
    }


    // CAMINO P2: 1 -> 2 -> 3 -> 9 -> 10 ->
    // Lista vacía y acepta lista de espera.
    // Resultado esperado: WAITLISTED

    @Test
    void testP2_EmptyRoomsWithWaitingList() {

        BookingRequest request =
                new BookingRequest("R2", "10:00", 15, true);

        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);

        verify(waitingList).add("R2", "10:00", 15);
        verifyNoInteractions(schedule);
        verifyNoMoreInteractions(waitingList);
    }


    // CAMINO P6: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8
    // Sala válida y disponible.
    // Resultado esperado: BOOKED

    @Test
    void testP6_SuccessfulBooking() {

        BookingRequest request =
                new BookingRequest("R6", "14:00", 10, false);

        List<Room> rooms = List.of(
                new Room("A", 30, true)
        );

        when(schedule.isAvailable("A", "14:00"))
                .thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);

        verify(schedule).isAvailable("A", "14:00");
        verify(schedule).reserve("A", "14:00", "R6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }


    // ENTRADA INVÁLIDA 1: Solicitud nula.
    // Excepción esperada: NullPointerException

    @Test
    void testNullRequest() {

        List<Room> rooms = List.of(
                new Room("A", 30, true)
        );

        assertThrows(
                NullPointerException.class,
                () -> service.assignRoom(null, rooms)
        );

        verifyNoInteractions(schedule, waitingList);
    }


    // ENTRADA INVÁLIDA 2: Cero asistentes.
    // Excepción esperada: IllegalArgumentException

    @Test
    void testZeroAttendees() {

        BookingRequest request =
                new BookingRequest("R8", "15:00", 0, false);

        List<Room> rooms = List.of(
                new Room("A", 30, true)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignRoom(request, rooms)
        );

        verifyNoInteractions(schedule, waitingList);
    }
}
