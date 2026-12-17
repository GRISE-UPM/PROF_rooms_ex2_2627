package es.upm.grise.profundizacion;

import java.util.List;
import java.util.Objects;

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

    // NullPointerException tests for null request and null room list

    // Camino 1: null request
    @Test
    void throwsNullPointerExceptionForNullRequest_Camino1() {
        assertThrows(NullPointerException.class, () -> service.assignRoom(null, List.of()));
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 5: null room list
    @Test
    void throwsNullPointerExceptionForNullRoomList_Camino5() {
        assertThrows(NullPointerException.class, () -> service.assignRoom(request(true), null));
        verifyNoInteractions(schedule, waitingList);
    }

    // IllegalArgumentException tests for invalid request data

    // Camino 2: attendees < 1
    @Test
    void rejectsInvalidRequestData_Camino2() {
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", "slot", 0, true), List.of()));
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 3: request id is null or blank
    @Test
    void rejectsInvalidRequestData_Camino3() {
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest(null, "slot", 1, true), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("", "slot", 1, true), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("\t", null, 1, true), List.of()));
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino 4: slot is null or blank
    @Test
    void rejectsInvalidRequestData_Camino4() {
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", null, 1, true), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", "", 1, true), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(new BookingRequest("id", "\t", 1, true), List.of()));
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
    void returnsWaitlistedWhenNoEligibleRoomIsAvailableAndWaitingListIsNotAccepted_Camino7() {
        when(schedule.isAvailable("room-1", "morning")).thenReturn(false);
        when(schedule.isAvailable("room-2", "morning")).thenReturn(false);

        BookingResult result = service.assignRoom(request(false), List.of(
                new Room("room-1", 10, true),
                new Room("room-2", 10, true)
        ));

        assertEquals(BookingResult.WAITLISTED, result);
        verify(schedule).isAvailable("room-1", "morning");
        verify(schedule).isAvailable("room-2", "morning");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Camino 8: UNAVAILABLE
    @Test
    void addsRequestToUNAVAILABLE_Camino8() {
        when(schedule.isAvailable("room-1", "morning")).thenReturn(false);
        when(schedule.isAvailable("room-2", "morning")).thenReturn(false);

        BookingResult result = service.assignRoom(request(true), List.of(
                new Room("room-1", 10, true),
                new Room("room-2", 10, true)
        ));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("room-1", "morning");
        verify(schedule).isAvailable("room-2", "morning");
        verifyNoMoreInteractions(schedule);
        verify(waitingList).add("request-1", "morning", 10);
        verifyNoMoreInteractions(waitingList);
    }

    // Extra tests for empty room list and waiting list behavior
    @Test
    void emptyRoomListIsValidAndReturnsUnavailableWhenWaitingListIsNotAccepted() {
        BookingResult result = service.assignRoom(request(false), List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Extra tests for waiting list behavior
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
}