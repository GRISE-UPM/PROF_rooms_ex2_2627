package es.upm.grise.profundizacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.upm.grise.profundizacion.RoomBookingService.*;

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
    @DisplayName("Camino 1 (N1->N2->N9->N11): lista vacía y sin espera devuelve UNAVAILABLE")
    void path1_emptyRoomsAndNoWaitingList_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-1", "10:00-12:00", 20, false);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Camino 2 (N1->N2->N9->N10): lista vacía y con espera registra y devuelve WAITLISTED")
    void path2_emptyRoomsAndAcceptsWaitingList_returnsWaitlisted() {
        BookingRequest request = new BookingRequest("REQ-2", "10:00-12:00", 20, true);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verifyNoInteractions(schedule);
        verify(waitingList).add("REQ-2", "10:00-12:00", 20);
        verifyNoMoreInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 3 (N1->N2->N3->N5->N7->N8): sala válida y libre reserva y devuelve BOOKED")
    void path3_validAvailableRoom_reservesAndReturnsBooked() {
        BookingRequest request = new BookingRequest("REQ-3", "10:00-12:00", 20, false);
        List<Room> rooms = List.of(new Room("AULA-1", 30, true));

        when(schedule.isAvailable("AULA-1", "10:00-12:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("AULA-1", "10:00-12:00");
        verify(schedule).reserve("AULA-1", "10:00-12:00", "REQ-3");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Camino 4 (N1->N2->N3->N4->N2->N9->N11): sala fuera de servicio devuelve UNAVAILABLE")
    void path4_roomOutOfService_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-4", "10:00-12:00", 20, false);
        List<Room> rooms = List.of(new Room("AULA-2", 30, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Camino 5 (N1->N2->N3->N5->N6->N2->N9->N11): sala con aforo insuficiente devuelve UNAVAILABLE")
    void path5_roomInsufficientCapacity_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-5", "10:00-12:00", 20, false);
        List<Room> rooms = List.of(new Room("AULA-3", 10, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Camino 6 (N1->N2->N3->N5->N7->N2->N9->N11): sala ocupada devuelve UNAVAILABLE")
    void path6_validRoomNotAvailable_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-6", "10:00-12:00", 20, false);
        List<Room> rooms = List.of(new Room("AULA-4", 30, true));

        when(schedule.isAvailable("AULA-4", "10:00-12:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("AULA-4", "10:00-12:00");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Entrada inválida: solicitud nula con lista válida lanza NullPointerException")
    void invalidRequest_nullRequest_throwsNullPointerException() {
        List<Room> rooms = List.of(new Room("AULA-1", 30, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Entrada inválida: solicitud con cero asistentes lanza IllegalArgumentException")
    void invalidRequest_zeroAttendees_throwsIllegalArgumentException() {
        BookingRequest request = new BookingRequest("REQ-INV", "10:00-12:00", 0, true);
        List<Room> rooms = List.of(new Room("AULA-1", 30, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}