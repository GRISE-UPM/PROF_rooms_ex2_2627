package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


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



    //PATH es 1 2 3 4 5 6 10, all goes well and gets booked
    @Test
    @DisplayName("1 2 3 4 5 6 10")
    void Path1Test() {
        Room r1 = new Room("R1", 30, true);
        List<Room> lista = List.of(r1);
        BookingRequest request = new BookingRequest("REQ1", "10:00", 20, false);

        when(schedule.isAvailable("R1", "10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, lista);

        assertEquals(BookingResult.BOOKED, result);

        verify(schedule).isAvailable("R1", "10:00");
        verify(schedule).reserve("R1", "10:00", "REQ1");
        verifyNoInteractions(waitingList);
    }

    //PATH es 1 2 7 8 10, room doesn't exist yet, gets in waiting list
    @Test
    @DisplayName("1 2 7 8 10")
    void Path2Test() {
        BookingRequest request = new BookingRequest("REQ2", "10:00", 20, true);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);

        verify(waitingList).add("REQ2", "10:00", 20);
        verifyNoInteractions(schedule);
    }

    //PATH es 1 2 7 9 10, room doesn't exist yet, doesnt get in waiting list
    @Test
    @DisplayName("1 2 7 9 10")
    void Path3Test() {
        BookingRequest request = new BookingRequest("REQ3", "10:00", 20, false);

        BookingResult result = service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }
    //PATH es 1 2 3 2 3 4 5 6 10, one room isn't in service and discarded, the second one is
    @Test
    @DisplayName("1 2 3 2 3 4 5 6 10")
    void Path4Test() {
        Room r1 = new Room("R1", 30, false);
        Room r2 = new Room("R2", 30, true);
        List<Room> lista = List.of(r1, r2);
        BookingRequest request = new BookingRequest("REQ4", "10:00", 20, false);

        when(schedule.isAvailable("R2", "10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, lista);

        assertEquals(BookingResult.BOOKED, result);

        verify(schedule, never()).isAvailable("R1", "10:00");
        verify(schedule).isAvailable("R2", "10:00");
        verify(schedule).reserve("R2", "10:00", "REQ4");
        verifyNoInteractions(waitingList);
    }
    //PATH es 1 2 3 4 2 3 4 5 6 10, one room cant fit atendees and discarded, the second one can
    @Test
    @DisplayName("1 2 3 4 2 3 4 5 6 10")
    void Path5Test() {
        Room r1 = new Room("R1", 15, true);
        Room r2 = new Room("R2", 30, true);
        List<Room> lista = List.of(r1, r2);
        BookingRequest request = new BookingRequest("REQ5", "10:00", 20, false);

        when(schedule.isAvailable("R2", "10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, lista);

        assertEquals(BookingResult.BOOKED, result);

        verify(schedule, never()).isAvailable("R1", "10:00");
        verify(schedule).isAvailable("R2", "10:00");
        verify(schedule).reserve("R2", "10:00", "REQ5");
        verifyNoInteractions(waitingList);
    }

    //PATH es 1 2 3 4 5 2 3 4 5 6 10, one room is not available at that time and is discarded, the second one is
    @Test
    @DisplayName("1 2 3 4 5 2 3 4 5 6 10")
    void Path6Test() {
        Room r1 = new Room("R1", 30, true);
        Room r2 = new Room("R2", 30, true);
        List<Room> lista = List.of(r1, r2);
        BookingRequest request = new BookingRequest("REQ6", "10:00", 20, false);

        when(schedule.isAvailable("R1", "10:00")).thenReturn(false);
        when(schedule.isAvailable("R2", "10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, lista);

        assertEquals(BookingResult.BOOKED, result);

        verify(schedule).isAvailable("R1", "10:00");
        verify(schedule).isAvailable("R2", "10:00");
        verify(schedule).reserve("R2", "10:00", "REQ6");
        verify(schedule, never()).reserve("R1", "10:00", "REQ6");
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Request es null Test")
    void nullRequestTest() {
        assertThrows(NullPointerException.class,
                () -> service.assignRoom(null, List.of()));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Requiset con 0 attendees Test")
    void zeroAttendeesTest() {
        BookingRequest request = new BookingRequest("REQ7", "10:00", 0, true);
        List<Room> lista = List.of(new Room("R1", 30, true));

        assertThrows(IllegalArgumentException.class,
                () -> service.assignRoom(request, lista));

        verifyNoInteractions(schedule, waitingList);
    }
}

