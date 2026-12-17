package es.upm.grise.profundizacion;

import static es.upm.grise.profundizacion.RoomBookingService.BookingResult.BOOKED;
import static es.upm.grise.profundizacion.RoomBookingService.BookingResult.UNAVAILABLE;
import static es.upm.grise.profundizacion.RoomBookingService.BookingResult.WAITLISTED;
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
import org.mockito.Mock;

import es.upm.grise.profundizacion.RoomBookingService.BookingRequest;
import es.upm.grise.profundizacion.RoomBookingService.Room;
import es.upm.grise.profundizacion.RoomBookingService.RoomSchedule;
import es.upm.grise.profundizacion.RoomBookingService.WaitingList;

class RoomBookingServiceTest {

    private static final String REQUEST_ID = "REQ-1";
    private static final String TIME_SLOT = "2026-12-18T10:00";
    private static final String ROOM_ID = "A1";
    private static final int ATTENDEES = 20;

    private RoomSchedule schedule;
    private WaitingList waitingList;
    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        schedule = mock(RoomSchedule.class);
        waitingList = mock(WaitingList.class);
        service = new RoomBookingService(schedule, waitingList);
    }

    private static BookingRequest request(boolean acceptsWaitingList) {
        return new BookingRequest(REQUEST_ID, TIME_SLOT, ATTENDEES, acceptsWaitingList);
    }

    @Test
    @DisplayName("C1: 1-2-7-9-10")
    void noRoomsAndNoWaitingListReturnsUnavailable() {
        assertEquals(UNAVAILABLE, service.assignRoom(request(false), List.of()));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C2: 1-2-7-8-10")
    void noRoomsAndWaitingListReturnsWaitlisted() {
        assertEquals(WAITLISTED, service.assignRoom(request(true), List.of()));

        verify(waitingList).add(REQUEST_ID, TIME_SLOT, ATTENDEES);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    @Test
    @DisplayName("C3: 1-2-3-2-7-9-10")
    void roomOutOfServiceIsSkipped() {
        Room room = new Room(ROOM_ID, 30, false);
        assertEquals(UNAVAILABLE, service.assignRoom(request(false), List.of(room)));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C4: 1-2-3-4-2-7-9-10")
    void roomWithoutEnoughCapacityIsSkipped() {
        Room room = new Room(ROOM_ID, ATTENDEES - 1, true);
        assertEquals(UNAVAILABLE, service.assignRoom(request(false), List.of(room)));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("C5: 1-2-3-4-5-2-7-9-10")
    void occupiedRoomIsNotReserved() {
        Room room = new Room(ROOM_ID, 30, true);
        when(schedule.isAvailable(ROOM_ID, TIME_SLOT)).thenReturn(false);
        assertEquals(UNAVAILABLE, service.assignRoom(request(false), List.of(room)));

        verify(schedule).isAvailable(ROOM_ID, TIME_SLOT);
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("C6: 1-2-3-4-5-6-10")
    void freeRoomIsBooked() {
        // Aforo igual al número de asistentes: valor límite válido
        Room room = new Room(ROOM_ID, ATTENDEES, true);
        when(schedule.isAvailable(ROOM_ID, TIME_SLOT)).thenReturn(true);
        assertEquals(BOOKED, service.assignRoom(request(false), List.of(room)));

        verify(schedule).isAvailable(ROOM_ID, TIME_SLOT);
        verify(schedule).reserve(ROOM_ID, TIME_SLOT, REQUEST_ID);
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Solicitud nula: NullPointerException")
    void nullRequestIsRejected() {
        List<Room> rooms = List.of(new Room(ROOM_ID, 30, true));
        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
 
    @Test
    @DisplayName("Cero asistentes: IllegalArgumentException")
    void zeroAttendeesIsRejected() {
        BookingRequest request = new BookingRequest(REQUEST_ID, TIME_SLOT, 0, true);
        List<Room> rooms = List.of(new Room(ROOM_ID, 30, true));
        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}