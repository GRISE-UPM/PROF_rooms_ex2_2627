package es.upm.grise.profundizacion;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import es.upm.grise.profundizacion.RoomBookingService.*;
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

    // Camino P1: 1 - 2 - 9 - 11 - 12
    @Test
    @DisplayName("P1: lista vacía y sin espera devuelve UNAVAILABLE")
    void p1_emptyRoomsWithoutWaitingList_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-1", "10:00-11:00", 10, false);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino P2: 1 - 2 - 9 - 10 - 12
    @Test
    @DisplayName("P2: lista vacía y con espera registra y devuelve WAITLISTED")
    void p2_emptyRoomsWithWaitingList_returnsWaitlisted() {
        BookingRequest request = new BookingRequest("REQ-2", "10:00-11:00", 10, true);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verifyNoInteractions(schedule);
        verify(waitingList).add("REQ-2", "10:00-11:00", 10);
        verifyNoMoreInteractions(waitingList);
    }

    // Camino P3: 1 - 2 - 3 - 4 - 2 - 9 - 11 - 12
    @Test
    @DisplayName("P3: sala fuera de servicio y sin espera devuelve UNAVAILABLE")
    void p3_roomOutOfServiceWithoutWaitingList_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-3", "10:00-11:00", 10, false);
        List<Room> rooms = List.of(new Room("R1", 20, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino P4: 1 - 2 - 3 - 5 - 6 - 2 - 9 - 11 - 12
    @Test
    @DisplayName("P4: sala con aforo insuficiente y sin espera devuelve UNAVAILABLE")
    void p4_insufficientCapacityWithoutWaitingList_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-4", "10:00-11:00", 10, false);
        List<Room> rooms = List.of(new Room("R2", 5, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino P5: 1 - 2 - 3 - 5 - 7 - 2 - 9 - 11 - 12
    @Test
    @DisplayName("P5: sala válida ocupada y sin espera devuelve UNAVAILABLE")
    void p5_validRoomUnavailableWithoutWaitingList_returnsUnavailable() {
        BookingRequest request = new BookingRequest("REQ-5", "10:00-11:00", 10, false);
        List<Room> rooms = List.of(new Room("R3", 15, true));
        when(schedule.isAvailable("R3", "10:00-11:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("R3", "10:00-11:00");
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Camino P6: 1 - 2 - 3 - 5 - 7 - 8 - 12
    @Test
    @DisplayName("P6: primera sala válida libre se reserva y devuelve BOOKED")
    void p6_validRoomAvailable_booksAndReturnsBooked() {
        BookingRequest request = new BookingRequest("REQ-6", "10:00-11:00", 10, false);
        List<Room> rooms = List.of(new Room("R4", 10, true));
        when(schedule.isAvailable("R4", "10:00-11:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("R4", "10:00-11:00");
        verify(schedule).reserve("R4", "10:00-11:00", "REQ-6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Entrada inválida 1: solicitud nula con lista válida
    @Test
    @DisplayName("Entrada inválida: solicitud nula lanza NullPointerException")
    void invalid_nullRequestWithValidRooms_throwsNullPointerException() {
        List<Room> rooms = List.of(new Room("R1", 20, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    // Entrada inválida 2: cero asistentes con el resto de datos válidos
    @Test
    @DisplayName("Entrada inválida: cero asistentes lanza IllegalArgumentException")
    void invalid_zeroAttendeesWithValidData_throwsIllegalArgumentException() {
        BookingRequest request = new BookingRequest("REQ-INV", "10:00-11:00", 0, false);
        List<Room> rooms = List.of(new Room("R1", 20, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}
