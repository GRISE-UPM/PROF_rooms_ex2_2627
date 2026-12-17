package es.upm.grise.profundizacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import es.upm.grise.profundizacion.RoomBookingService.*;

class RoomBookingServiceTest {
    private final RoomSchedule schedule = mock(RoomSchedule.class);
    private final WaitingList waitingList = mock(WaitingList.class);
    private final RoomBookingService service = new RoomBookingService(schedule, waitingList);

    @Test
    void p1_listaVaciaSinEspera() {
        BookingRequest request = new BookingRequest("R1", "10:00", 10, false);
        List<Room> rooms = List.of();

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void p2_listaVaciaConEspera() {
        BookingRequest request = new BookingRequest("R1", "10:00", 10, true);
        List<Room> rooms = List.of();

        assertEquals(BookingResult.WAITLISTED, service.assignRoom(request, rooms));
        verify(waitingList).add("R1", "10:00", 10);
        verifyNoMoreInteractions(schedule, waitingList);
    }

    @Test
    void p3_salaFueraDeServicio() {
        BookingRequest request = new BookingRequest("R1", "10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 10, false));

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void p4_aforoInsuficiente() {
        BookingRequest request = new BookingRequest("R1", "10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 9, true));

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void p5_salaOcupada() {
        BookingRequest request = new BookingRequest("R1", "10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 10, true));
        when(schedule.isAvailable("A", "10:00")).thenReturn(false);

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(request, rooms));
        verify(schedule).isAvailable("A", "10:00");
        verifyNoMoreInteractions(schedule, waitingList);
    }

    @Test
    void p6_salaDisponible() {
        BookingRequest request = new BookingRequest("R1", "10:00", 10, true);
        List<Room> rooms = List.of(new Room("A", 10, true));
        when(schedule.isAvailable("A", "10:00")).thenReturn(true);

        assertEquals(BookingResult.BOOKED, service.assignRoom(request, rooms));
        InOrder order = inOrder(schedule);
        order.verify(schedule).isAvailable("A", "10:00");
        order.verify(schedule).reserve("A", "10:00", "R1");
        verifyNoMoreInteractions(schedule, waitingList);
    }

    @Test
    void solicitudNula() {
        List<Room> rooms = List.of(new Room("A", 10, true));

        assertThrowsExactly(NullPointerException.class,
                () -> service.assignRoom(null, rooms));
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    void ceroAsistentes() {
        BookingRequest request = new BookingRequest("R1", "10:00", 0, false);
        List<Room> rooms = List.of(new Room("A", 10, true));

        assertThrowsExactly(IllegalArgumentException.class,
                () -> service.assignRoom(request, rooms));
        verifyNoInteractions(schedule, waitingList);
    }
}

