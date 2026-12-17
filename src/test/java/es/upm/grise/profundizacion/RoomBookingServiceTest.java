package es.upm.grise.profundizacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.upm.grise.profundizacion.RoomBookingService.*;

class RoomBookingServiceTest {
    private final RoomSchedule schedule;
    private final WaitingList waitingList;
    private final BookingRequest request;
    private final RoomBookingService service = new RoomBookingService(schedule, waitingList);
    // caso 1 : sala libre y reservada
    @Test
    void salaLibre_reservada() {
        var rooms = List.of(
        new RoomBookingService.Room("A", 20, true)
        );
    }


    //caso 2: solicitud nula
    @Test
    void solicitudNull() {
        assertThrows(
            NullPointerException.class,
            () -> service.assignRoom(
                null,
                List.of(new RoomBookingService.Room("A", 20, true))
            )
        );  
    }


    //caso 3: sin asistentes
    @Test
    void sinAsistentes() {
        assertThrows(
            IllegalArgumentException.class,
    }
}


