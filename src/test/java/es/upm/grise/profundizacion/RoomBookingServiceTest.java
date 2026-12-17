package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.LinkedList;


class RoomBookingServiceTest {
    
    // dependencias
    private RoomBookingService rbs;
    private RoomSchedule sch;
    private WaitingList wtlst;

    // BeforeEach para antes de cada test
    @BeforeEach
    void setUp() {
        sch = mock(RoomSchedule.class);
        wtlst = mock(WaitingList.class);
        rbs = new RoomBookingService(sch, wtlst);
    }

    // test identificado en el diagrama como NullValues
    @Test           // Test request = null      Solicitud de una lista valida con una solicitud nula
    void testAssignRoomNullValues() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        assertThrows(NullPointerException.class, () -> rbs.assignRoom(null, rlst));
    }

    // test identificado en el diagrama como NullValues2
    @Test           // Test room list = null   
    void testAssignRoomNullValues2() throws Exception {
        BookingRequest rqst = new BookingRequest("id", "timeSlot", 20, true);
        assertThrows(NullPointerException.class, () -> rbs.assignRoom(rqst, null));
    }

    // test identificado en el diagrama como IncorrectValues
    @Test           // Test attendees < 1       Solicitud de 0 asistentes con los demas datos validos
    void testAssignRoomIncorrectValues() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest("id", "timeSlot", 0, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como IncorrectValues2
    @Test           // Test id = null
    void testAssignRoomIncorrectValues2() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest(null, "timeSlot", 1, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como IncorrectValues3
    @Test           // Test timeSlot = null
    void testAssignRoomIncorrectValues3() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest("id", null, 1, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como IncorrectValues4
    @Test           // Test id empty
    void testAssignRoomIncorrectValues4() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest("", "timeSlot", 1, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como IncorrectValues5
    @Test           // Test timeSlot empty
    void testAssignRoomIncorrectValues5() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest("id", "", 1, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como IncorrectValues6
    @Test           // Test id only spaces
    void testAssignRoomIncorrectValues6() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest("    ", "timeSlot", 1, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como IncorrectValues7
    @Test           // Test timeSlot only spaces
    void testAssignRoomIncorrectValues7() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        BookingRequest rqst = new BookingRequest("    ", null, 1, true);
        assertThrows(IllegalArgumentException.class, () -> rbs.assignRoom(rqst, rlst));
    }

    // test identificado en el diagrama como Booked
    @Test           // Test Booked
    void testAssignRoomBooked() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        Room rm1 = new Room("id_room1", 2, true);
        rlst.add(rm1);
        BookingRequest rqst = new BookingRequest("id_booking1", "timeSlot", 1, true);
        when(sch.isAvailable("id_room1", "timeSlot")).thenReturn(true);
        assertEquals(BookingResult.BOOKED, rbs.assignRoom(rqst, rlst));
        verify(sch, atLeastOnce()).isAvailable("id_room1", "timeSlot");
        verify(sch, atLeastOnce()).reserve("id_room1", "timeSlot", "id_booking1");
    }

    // test identificado en el diagrama como Waitlisted
    @Test           // Test Waitlisted
    void testAssignRoomWaitlisted() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        Room rm1 = new Room("id_room1", 2, true);
        rlst.add(rm1);
        BookingRequest rqst = new BookingRequest("id_booking1", "timeSlot", 1, true);
        when(sch.isAvailable("id_room1", "timeSlot")).thenReturn(false);
        assertEquals(BookingResult.WAITLISTED, rbs.assignRoom(rqst, rlst));
        verify(sch, atLeastOnce()).isAvailable("id_room1", "timeSlot");
        verify(sch, never()).reserve("id_room1", "timeSlot", "id_booking1");
        verify(wtlst, atLeastOnce()).add("id_booking1", "timeSlot", 1);
    }

    // test identificado en el diagrama como Unavailable
    @Test           // Test Unavailable
    void testAssignRoomUnavailable() throws Exception {
        LinkedList<Room> rlst = new LinkedList<Room>();
        Room rm1 = new Room("id_room1", 2, true);
        rlst.add(rm1);
        BookingRequest rqst = new BookingRequest("id_booking1", "timeSlot", 1, false);
        when(sch.isAvailable("id_room1", "timeSlot")).thenReturn(false);
        assertEquals(BookingResult.UNAVAILABLE, rbs.assignRoom(rqst, rlst));
        verify(sch, atLeastOnce()).isAvailable("id_room1", "timeSlot");
        verify(sch, never()).reserve("id_room1", "timeSlot", "id_booking1");
        verifyNoInteractions(wtlst);
    }
}

