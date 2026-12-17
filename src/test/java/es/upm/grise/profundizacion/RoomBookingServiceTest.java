package es.upm.grise.profundizacion;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

import java.util.List;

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

    // Camino C1: 1-2-7-9-10 Sin salas disponibles y lista de espera no admitida
    @Test
    public void testAssignRoom_Unavailable() {
        BookingRequest request = new BookingRequest("req1", "10:00-11:00", 5, false);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino C2: 1-2-7-8-10 Sin salas disponibles y lista de espera admitida
    @Test
    public void testAssignRoom_Waiting() {
        BookingRequest request = new BookingRequest("req2", "11:00-12:00", 3, true);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("req2", "11:00-12:00", 3);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    // Camino C3: 1-2-3-2-7-9-10 Sala fuera de servicio y lista de espera no admitida
    @Test
    public void testAssignRoom_Unavailable_Service() {
        BookingRequest request = new BookingRequest("req3", "12:00-13:00", 5, false);
        // Aforo suficiente: solo se descarta por estar fuera de servicio
        List<Room> rooms = List.of(new Room("room1", 5, false));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino C4: 1-2-3-4-2-7-9-10 Sala con capacidad insuficiente y lista de espera no admitida
    @Test
    public void testAssignRoom_InsufficientCapacity() {
        BookingRequest request = new BookingRequest("req4", "13:00-14:00", 5, false);
        List<Room> rooms = List.of(new Room("room1", 4, true));

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    // Camino C5: 1-2-3-4-5-2-7-9-10 Sala adecuada pero ocupada y lista de espera no admitida
    @Test
    public void testAssignRoom_Occupied() {
        BookingRequest request = new BookingRequest("req5", "14:00-15:00", 5, false);
        List<Room> rooms = List.of(new Room("room1", 6, true));

        when(schedule.isAvailable("room1", "14:00-15:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule).isAvailable("room1", "14:00-15:00");
        verifyNoMoreInteractions(schedule); // no se llama a reserve
        verifyNoInteractions(waitingList);
    }

    // Camino C6: 1-2-3-4-5-6-10 Sala adecuada y libre, reserva realizada
    @Test
    public void testAssignRoom_Booked() {
        BookingRequest request = new BookingRequest("req6", "15:00-16:00", 3, false);
        // Aforo igual al número de asistentes (valor límite). room2 no llega a consultarse
        List<Room> rooms = List.of(new Room("room1", 3, true), new Room("room2", 4, true));

        when(schedule.isAvailable("room1", "15:00-16:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("room1", "15:00-16:00");
        verify(schedule).reserve("room1", "15:00-16:00", "req6");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    // Entrada inválida: solicitud nula con una lista válida
    @Test
    public void testAssignRoom_NullRequest() {
        List<Room> rooms = List.of(new Room("room1", 6, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    // Entrada inválida: cero asistentes con los demás datos válidos
    @Test
    public void testAssignRoom_ZeroAttendees() {
        BookingRequest request = new BookingRequest("req7", "16:00-17:00", 0, true);
        List<Room> rooms = List.of(new Room("room1", 6, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}