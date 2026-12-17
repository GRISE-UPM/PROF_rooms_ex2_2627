
package es.upm.grise.profundizacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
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

    // CAMINO 1: 1-2-8-11
    @Test
    public void Test_1() {
        BookingRequest request =
                new BookingRequest("R1", "09:00", 10, false);

        BookingResult result =
                service.assignRoom(request, List.of());

        assertEquals(BookingResult.UNAVAILABLE, result);

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // CAMINO 2: 1-2-8-9-10
    @Test
    public void Test_2() {
        BookingRequest request =
                new BookingRequest("R1", "09:00", 10, true);

        BookingResult result =
                service.assignRoom(request, List.of());

        assertEquals(BookingResult.WAITLISTED, result);

        verify(waitingList).add("R1", "09:00", 10);
        verifyNoInteractions(schedule);
    }

    // CAMINO 3: 1-2-3-2-8-11
    @Test
    public void Test_3() {
        BookingRequest request =
                new BookingRequest("R1", "09:00", 10, false);

        Room room = new Room("A1", 20, false);

        BookingResult result =
                service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // CAMINO 4: 1-2-3-4-2-8-11
    @Test
    public void Test_4() {
        BookingRequest request =
                new BookingRequest("R1", "09:00", 30, false);

        Room room = new Room("A1", 20, true);

        BookingResult result =
                service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);

        verifyNoInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // CAMINO 5: 1-2-3-4-5-2-8-11
    @Test
    public void Test_5() {
        BookingRequest request =
                new BookingRequest("R1", "09:00", 10, false);

        Room room = new Room("A1", 20, true);

        when(schedule.isAvailable("A1", "09:00"))
                .thenReturn(false);

        BookingResult result =
                service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.UNAVAILABLE, result);

        verify(schedule).isAvailable("A1", "09:00");
        verify(schedule, never())
                .reserve(anyString(), anyString(), anyString());

        verifyNoInteractions(waitingList);
    }

    // CAMINO 6: 1-2-3-4-5-6-7
    @Test
    public void Test_6() {
        BookingRequest request =
                new BookingRequest("R1", "09:00", 10, false);

        Room room = new Room("A1", 20, true);

        when(schedule.isAvailable("A1", "09:00"))
                .thenReturn(true);

        BookingResult result =
                service.assignRoom(request, List.of(room));

        assertEquals(BookingResult.BOOKED, result);

        verify(schedule).isAvailable("A1", "09:00");
        verify(schedule).reserve("A1", "09:00", "R1");

        verifyNoInteractions(waitingList);
    }
}
