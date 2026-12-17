package es.upm.grise.profundizacion;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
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


    private static BookingRequest request(boolean acceptWaitingList) {
        return new BookingRequest("request-1", "morning", 10, acceptWaitingList);
    }

    // NullPointerException tests for null request and null room list

    // Camino 1: null request
    @Test
    void throwsNullPointerExceptionForNullRequest_Camino1() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> service.assignRoom(null, List.of()));
        assertNotNull(exception);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 5: null room list
    @Test
    void throwsNullPointerExceptionForNullRoomList_Camino5() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> service.assignRoom(request(true), null));
        assertNotNull(exception);
        verifyNoInteractions(schedule, waitingList);
    }

    // IllegalArgumentException tests for invalid request data

    // Camino 2: attendees < 1
    @Test
    void rejectsInvalidRequestData_Camino2() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", "slot", 0, true), List.of()));
        assertNotNull(exception);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 3: request id is null or blank
    @Test
    void rejectsInvalidRequestData_Camino3() {
        IllegalArgumentException exceptionForNull = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest(null, "slot", 1, true), List.of()));
        assertNotNull(exceptionForNull);

        IllegalArgumentException exceptionForEmpty = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("", "slot", 1, true), List.of()));
        assertNotNull(exceptionForEmpty);

        IllegalArgumentException exceptionForWhitespace = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("\t", "slot", 1, true), List.of()));
        assertNotNull(exceptionForWhitespace);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 4: slot is null or blank
    @Test
    void rejectsInvalidRequestData_Camino4() {
        IllegalArgumentException exceptionForNull = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", null, 1, true), List.of()));
        assertNotNull(exceptionForNull);

        IllegalArgumentException exceptionForEmpty = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", "", 1, true), List.of()));
        assertNotNull(exceptionForEmpty);

        IllegalArgumentException exceptionForWhitespace = assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", "\t", 1, true), List.of()));
        assertNotNull(exceptionForWhitespace);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 6: BOOKED
    @Test
    void booksFirstAvailableEligibleRoomInCandidateOrder_Camino6() {
        when(schedule.isAvailable("room-1", "morning")).thenReturn(false);
        when(schedule.isAvailable("room-2", "morning")).thenReturn(true);

        BookingResult result = service.assignRoom(request(true), List.of(
                new Room("room-1", 10, true),
                new Room("room-2", 10, true)
        ));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("room-1", "morning");
        verify(schedule).isAvailable("room-2", "morning");
        verify(schedule).reserve("room-2", "morning", "request-1");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Camino 7: WAITLISTED
    @Test
    void addsRequestToWaitingListWhenNoEligibleRoomIsAvailableAndWaitingListIsAccepted_Camino7() {
        when(schedule.isAvailable("room-1", "morning")).thenReturn(false);
        when(schedule.isAvailable("room-2", "morning")).thenReturn(false);

        BookingResult result = service.assignRoom(request(true), List.of(
                new Room("room-1", 10, true),
                new Room("room-2", 10, true)
        ));

        assertEquals(BookingResult.WAITLISTED, result);
        verify(schedule).isAvailable("room-1", "morning");
        verify(schedule).isAvailable("room-2", "morning");
        verifyNoMoreInteractions(schedule);
        verify(waitingList).add("request-1", "morning", 10);
        verifyNoMoreInteractions(waitingList);
    }

    // Camino 8: UNAVAILABLE
    @Test
    void returnsUnavailableWhenNoEligibleRoomIsAvailableAndWaitingListIsNotAccepted_Camino8() {
        when(schedule.isAvailable("room-1", "morning")).thenReturn(false);
        when(schedule.isAvailable("room-2", "morning")).thenReturn(false);

        BookingResult result = service.assignRoom(request(false), List.of(
                new Room("room-1", 10, true),
                new Room("room-2", 10, true)
        ));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("room-1", "morning");
        verify(schedule).isAvailable("room-2", "morning");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Extra tests for empty room list and waiting list behavior
    @Test
    void emptyRoomListIsValidAndReturnsUnavailableWhenWaitingListIsNotAccepted() {
        BookingResult result = service.assignRoom(request(false), List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void returnsUnavailableWhenEligibleRoomsAreOccupiedAndWaitingListIsNotAccepted() {
        when(schedule.isAvailable("room-1", "morning")).thenReturn(false);

        BookingResult result = service.assignRoom(request(false), List.of(new Room("room-1", 10, true)));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("room-1", "morning");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }
}