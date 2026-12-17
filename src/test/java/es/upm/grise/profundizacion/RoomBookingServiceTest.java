package es.upm.grise.profundizacion;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.mockito.junit.jupiter.MockitoExtension;

import es.upm.grise.profundizacion.RoomBookingService.BookingRequest;
import es.upm.grise.profundizacion.RoomBookingService.BookingResult;
import es.upm.grise.profundizacion.RoomBookingService.Room;
import es.upm.grise.profundizacion.RoomBookingService.RoomSchedule;
import es.upm.grise.profundizacion.RoomBookingService.WaitingList;

@ExtendWith(MockitoExtension.class)
class RoomBookingServiceTest {
    // Implemente aquí las pruebas del método assignRoom.

    @Mock
    private RoomSchedule roomSchedule;

    @Mock
    private WaitingList wList;

    private RoomBookingService rbs;

    @BeforeEach
    void bfEach() {
        rbs = new RoomBookingService(roomSchedule, wList);
    }

    @Test // Camino 1 Booked
    void assignRoomBookedTest() {
        BookingRequest bkr = new BookingRequest("r1", "10pm", 2, false);
        Room r = new Room("1", 4, true);
        List<Room> lr = new ArrayList<>();
        lr.add(r);
        assertEquals(BookingResult.BOOKED, rbs.assignRoom(bkr, lr));

        verify(roomSchedule).reserve("1", "10pm", "r1");
        verifyNoInteractions(wList);
    }

    @Test // Camino 2 Unavailable
    void assignRoomUnavailableTest() {
        BookingRequest bkr = new BookingRequest("r1", "10pm", 3, false);
        
        Room r1 = new Room("1", 4, false);
        List<Room> lr = new ArrayList<>();
        lr.add(r1);
        

        assertEquals(BookingResult.UNAVAILABLE, rbs.assignRoom(bkr, lr));

        verifyNoInteractions(roomSchedule, wList);
    }

    @Test // Camino 3 Waitlisted
    void assignRoomWaitlistedTest() {
        BookingRequest bkr = new BookingRequest("r1", "10pm", 3, true);
        Room r = new Room("1", 4, true);
        List<Room> lr = new ArrayList<>();
        lr.add(r);
        assertEquals(BookingResult.WAITLISTED, rbs.assignRoom(bkr, lr));

        verify(roomSchedule, never()).reserve(any(), any(), any());
        verify(wList).add("r1", "10pm", 3);
    }


    @Test // Solicitud nula y lista valida
    void assignRoomIllegalTest() {
        List<Room> lr = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, 
            () -> rbs.assignRoom(null, lr));
        
    }

    @Test // Solicitud con cero assitentes con los demas datos validos
    public void assignRoomIllegalAtendeesTest(){
        List<Room> lr = new ArrayList<>();
        assertThrows(IllegalArgumentException.class,
                () -> rbs.assignRoom(new BookingRequest("r1", "10pm", 0, false), lr));
    }


    



    
    
}

