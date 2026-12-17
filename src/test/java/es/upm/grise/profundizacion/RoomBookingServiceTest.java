package es.upm.grise.profundizacion;

import es.upm.grise.profundizacion.RoomBookingService.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomBookingServiceTest {

    @Mock
    private RoomSchedule schedule;

    @Mock
    private WaitingList waitingList;

    private RoomBookingService service;

    @BeforeEach
    void setUp() {
        service = new RoomBookingService(schedule, waitingList);
    }

    @Test
    @DisplayName("Camino 1: 1-2-3-4-6-8-9-13, sala en servicio con aforo y libre, BOOKED")
    void camino1_salaLibre_devuelveBooked() {
        BookingRequest request = new BookingRequest("R1", "Lunes 10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 20, true));
        when(schedule.isAvailable("A", "Lunes 10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).reserve("A", "Lunes 10:00", "R1");
        verify(waitingList, never()).add(anyString(), anyString(), anyInt());
    }

    @Test
    @DisplayName("Camino 2: 1-2-3-4-5-3-4-6-8-9-13, primera sala fuera de servicio, segunda libre, BOOKED")
    void camino2_salaFueraDeServicio_reservaSiguiente() {
        BookingRequest request = new BookingRequest("R2", "Lunes 10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 20, false), new Room("B", 20, true));
        when(schedule.isAvailable("B", "Lunes 10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule, never()).isAvailable("A", "Lunes 10:00");
        verify(schedule).reserve("B", "Lunes 10:00", "R2");
    }

    @Test
    @DisplayName("Camino 3: 1-2-3-4-6-7-3-4-6-8-9-13, primera sala sin aforo, segunda libre, BOOKED")
    void camino3_salaSinAforo_reservaSiguiente() {
        BookingRequest request = new BookingRequest("R3", "Lunes 10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 5, true), new Room("B", 20, true));
        when(schedule.isAvailable("B", "Lunes 10:00")).thenReturn(true);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.BOOKED, result);
        verify(schedule, never()).isAvailable("A", "Lunes 10:00");
        verify(schedule).reserve("B", "Lunes 10:00", "R3");
    }

    @Test
    @DisplayName("Camino 4: 1-2-3-4-6-8-5-3-10-11-13, sala ocupada y sin espera, UNAVAILABLE")
    void camino4_salaOcupadaSinEspera_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R4", "Lunes 10:00", 10, false);
        List<Room> rooms = List.of(new Room("A", 20, true));
        when(schedule.isAvailable("A", "Lunes 10:00")).thenReturn(false);

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
        verify(waitingList, never()).add(anyString(), anyString(), anyInt());
    }

    @Test
    @DisplayName("Camino 5: 1-2-3-10-12-13, lista de salas vacía y con espera, WAITLISTED")
    void camino5_listaVaciaConEspera_devuelveWaitlisted() {
        BookingRequest request = new BookingRequest("R5", "Lunes 10:00", 10, true);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("R5", "Lunes 10:00", 10);
        verify(schedule, never()).isAvailable(anyString(), anyString());
        verify(schedule, never()).reserve(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Camino 6: 1-2-3-10-11-13, lista de salas vacía y sin espera, UNAVAILABLE")
    void camino6_listaVaciaSinEspera_devuelveUnavailable() {
        BookingRequest request = new BookingRequest("R6", "Lunes 10:00", 10, false);
        List<Room> rooms = List.of();

        BookingResult result = service.assignRoom(request, rooms);

        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Entrada inválida: solicitud nula con lista válida, NullPointerException")
    void entradaInvalida_solicitudNula_lanzaNullPointerException() {
        List<Room> rooms = List.of(new Room("A", 20, true));

        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Entrada inválida: cero asistentes con los demás datos válidos, IllegalArgumentException")
    void entradaInvalida_ceroAsistentes_lanzaIllegalArgumentException() {
        BookingRequest request = new BookingRequest("R7", "Lunes 10:00", 0, true);
        List<Room> rooms = List.of(new Room("A", 20, true));

        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}
