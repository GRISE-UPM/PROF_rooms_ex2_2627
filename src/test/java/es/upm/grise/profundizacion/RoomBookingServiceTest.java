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
import org.junit.jupiter.api.Test;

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


    // Camino C1: 1 -> 2 -> 7 -> 8 -> 10
    @Test
    void c1_noRooms_acceptsWaitingList_isWaitlisted() {
        BookingRequest request = new BookingRequest("r1", "10:00-11:00", 5, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("r1", "10:00-11:00", 5);
        verifyNoInteractions(schedule);
        verifyNoMoreInteractions(waitingList);
    }

    // Camino C2: 1 -> 2 -> 7 -> 9 -> 10
    @Test
    void c2_noRooms_noWaitingList_isUnavailable() {
        BookingRequest request = new BookingRequest("r2", "11:00-12:00", 5, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Camino C3: 1 -> 2 -> 3 -> 2 -> 7 -> 9 -> 10
    @Test
    void c3_roomOutOfService_noWaitingList_isUnavailable() {
        BookingRequest request = new BookingRequest("r3", "12:00-13:00", 2, false);
        List<Room> rooms = List.of(new Room("room1", 10, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Camino C4: 1 -> 2 -> 3 -> 4 -> 2 -> 7 -> 8 -> 10
    @Test
    void c4_roomTooSmall_acceptsWaitingList_isWaitlisted() {
        BookingRequest request = new BookingRequest("r4", "13:00-14:00", 6, true);
        List<Room> rooms = List.of(new Room("room1", 4, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("r4", "13:00-14:00", 6);
        verifyNoInteractions(schedule);
        verifyNoMoreInteractions(waitingList);
    }

    // Camino C5: 1 -> 2 -> 3 -> 4 -> 5 -> 2 -> 7 -> 9 -> 10
    @Test
    void c5_roomBusy_noWaitingList_isUnavailable() {
        BookingRequest request = new BookingRequest("r5", "14:00-15:00", 3, false);
        List<Room> rooms = List.of(new Room("room1", 4, true));
        when(schedule.isAvailable("room1", "14:00-15:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("room1", "14:00-15:00");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Camino C6: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 10
    @Test
    void c6_roomAvailable_isBooked() {
        BookingRequest request = new BookingRequest("r6", "15:00-16:00", 3, true);
        List<Room> rooms = List.of(new Room("room1", 4, true));
        when(schedule.isAvailable("room1", "15:00-16:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("room1", "15:00-16:00");
        verify(schedule).reserve("room1", "15:00-16:00", "r6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // ---------------- Entradas inválidas ----------------

    @Test
    void nullRequest_throwsNullPointerException() {
        List<Room> rooms = List.of(new Room("room1", 4, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    void zeroAttendees_throwsIllegalArgumentException() {
        BookingRequest request = new BookingRequest("r7", "16:00-17:00", 0, true);
        List<Room> rooms = List.of(new Room("room1", 4, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }
}
