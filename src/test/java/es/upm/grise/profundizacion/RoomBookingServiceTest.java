package es.upm.grise.profundizacion;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import es.upm.grise.profundizacion.RoomBookingService.BookingRequest;
import es.upm.grise.profundizacion.RoomBookingService.BookingResult;
import es.upm.grise.profundizacion.RoomBookingService.Room;
import es.upm.grise.profundizacion.RoomBookingService.RoomSchedule;
import es.upm.grise.profundizacion.RoomBookingService.WaitingList;

class RoomBookingServiceTest {

     @Test
    void nullListaValida() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        List<Room> rooms = List.of(new Room("ROOM-7", 10, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void ceroAsistentes() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-8", "SUN-15", 0, true);
        List<Room> rooms = List.of(new Room("ROOM-8", 10, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }


    @Test
    void path1_2_3_4_5_6_10_booksTheAvailableRoom() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-1", "MON-09", 4, true);
        Room room = new Room("ROOM-1", 10, true);

        when(schedule.isAvailable("ROOM-1", "MON-09")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).reserve("ROOM-1", "MON-09", "REQ-1");
        verifyNoInteractions(waitingList);
    }

    @Test
    void path1_2_3_7_8_10_waitlistsWhenNoRoomIsAvailable() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-2", "TUE-10", 6, true);
        Room room = new Room("ROOM-2", 12, true);

        when(schedule.isAvailable("ROOM-2", "TUE-10")).thenReturn(false);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("REQ-2", "TUE-10", 6);
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
    }

    @Test
    void path1_2_3_7_9_10_returnsUnavailableWhenWaitingListIsNotAccepted() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-3", "WED-11", 8, false);
        Room room = new Room("ROOM-3", 20, true);

        when(schedule.isAvailable("ROOM-3", "WED-11")).thenReturn(false);

        BookingResult result = service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(waitingList);
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
    }

    @Test
    void path1_2_3_2_3_4_5_6_10_skipsOutOfServiceRoomAndBooksNextRoom() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-4", "THU-12", 5, true);
        Room outOfService = new Room("ROOM-X", 30, false);
        Room available = new Room("ROOM-4", 15, true);

        when(schedule.isAvailable("ROOM-4", "THU-12")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(outOfService, available));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule, never()).isAvailable("ROOM-X", "THU-12");
        verify(schedule).reserve("ROOM-4", "THU-12", "REQ-4");
    }

    @Test
    void path1_2_3_4_2_3_4_5_6_10_skipsUnderCapacityRoomAndBooksNextRoom() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-5", "FRI-13", 10, true);
        Room tooSmall = new Room("ROOM-S", 8, true);
        Room sufficient = new Room("ROOM-5", 12, true);

        when(schedule.isAvailable("ROOM-5", "FRI-13")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(tooSmall, sufficient));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule, never()).isAvailable("ROOM-S", "FRI-13");
        verify(schedule).reserve("ROOM-5", "FRI-13", "REQ-5");
    }

    @Test
    void path1_2_3_4_5_2_3_4_5_6_10_skipsUnavailableRoomAndBooksNextRoom() {
        RoomSchedule schedule = mock(RoomSchedule.class);
        WaitingList waitingList = mock(WaitingList.class);
        RoomBookingService service = new RoomBookingService(schedule, waitingList);
        BookingRequest request = new BookingRequest("REQ-6", "SAT-14", 7, true);
        Room unavailable = new Room("ROOM-A", 20, true);
        Room available = new Room("ROOM-B", 20, true);

        when(schedule.isAvailable("ROOM-A", "SAT-14")).thenReturn(false);
        when(schedule.isAvailable("ROOM-B", "SAT-14")).thenReturn(true);

        BookingResult result = service.assignRoom(request, List.of(unavailable, available));

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("ROOM-A", "SAT-14");
        verify(schedule).isAvailable("ROOM-B", "SAT-14");
        verify(schedule).reserve("ROOM-B", "SAT-14", "REQ-6");
        verifyNoInteractions(waitingList);
    }

}

