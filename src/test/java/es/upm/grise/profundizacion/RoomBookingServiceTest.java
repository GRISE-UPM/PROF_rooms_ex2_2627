package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class RoomBookingServiceTest {
    @Test
    void camino1() {
        // 1-2-3-10-13-14
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-1", "09:00", 2, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void camino2() {
        // 1-2-3-4-5-3-10-13-14
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-2", "09:00", 2, false);
        List<Room> rooms = List.of(new Room("R1", 10, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void camino3() {
        // 1-2-3-4-5-6-3-10-13-14
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-3", "09:00", 2, false);
        List<Room> rooms = List.of(new Room("R1", 1, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void camino4() {
        // 1-2-3-4-5-6-7-3-10-13-14
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-4", "09:00", 2, false);
        List<Room> rooms = List.of(new Room("R1", 10, true));
        when(schedule.isAvailable("R1", "09:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("R1", "09:00");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    void camino5() {
        //  1-2-3-4-5-6-7-8-9-14
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-5", "09:00", 2, false);
        List<Room> rooms = List.of(new Room("R1", 10, true));
        when(schedule.isAvailable("R1", "09:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("R1", "09:00");
        verify(schedule).reserve("R1", "09:00", "REQ-5");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    void camino6() {
        //  1-2-3-10-11-12-14
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-6", "09:00", 2, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("REQ-6", "09:00", 2);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    @Test
    void nullRequest_throwsNullPointerException() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        List<Room> rooms = List.of(new Room("R1", 10, true));

        assertThrows(NullPointerException.class, ()->service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void zeroAttendees_throwsIllegalArgumentException() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-8", "09:00", 0, false);
        List<Room> rooms = List.of(new Room("R1", 10, true));

        assertThrows(IllegalArgumentException.class, ()->service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}

