package es.upm.grise.profundizacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.upm.grise.profundizacion.RoomBookingService.*;

@ExtendWith({MockitoExtension.class})
class RoomBookingServiceTest {

    @Mock
    RoomSchedule schedule;

    @Mock
    WaitingList waitingList;

    RoomBookingService service;

    @BeforeEach
    void setUp() {
        service = new RoomBookingService(schedule, waitingList);
    }

    @Test
    @DisplayName("La primera sala libre devuelve BOOKED (Camino 1)")
    void primeraSalaLibre_devuelveBooked() {
        // Arrange
        BookingRequest request = new BookingRequest("1", "LUNES", 20, false);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, true));

        when(schedule.isAvailable("A1", "LUNES")).thenReturn(true);

        // Act
        BookingResult result = service.assignRoom(request, rooms);

        // Assert
        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A1", "LUNES");
        verify(schedule).reserve("A1", "LUNES", "1");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Si la primera sala fuera de servicio devuelve BOOKED con la segunda (Camino 2)")
    void primeraSalaFueraDeServicio_reservaLaSegunda() {
        // Arrange
        BookingRequest request = new BookingRequest("2", "MARTES", 20, false);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, false));
        rooms.add(new Room("A2", 30, true));

        when(schedule.isAvailable("A2", "MARTES")).thenReturn(true);

        // Act
        BookingResult result = service.assignRoom(request, rooms);

        // Assert
        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A2", "MARTES");
        verify(schedule).reserve("A2", "MARTES", "2");
        // La sala fuera de servicio (A1) no debe consultarse en la agenda
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Si la primera sala no tiene aforo suficiente devuelve BOOKED con la segunda (Camino 3)")
    void primeraSalaSinAforo_reservaLaSegunda() {
        // Arrange
        BookingRequest request = new BookingRequest("3", "MIERCOLES", 20, false);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 19, true));
        rooms.add(new Room("A2", 20, true));

        when(schedule.isAvailable("A2", "MIERCOLES")).thenReturn(true);

        // Act
        BookingResult result = service.assignRoom(request, rooms);

        // Assert
        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A2", "MIERCOLES");
        verify(schedule).reserve("A2", "MIERCOLES", "3");
        // La sala sin aforo suficiente (A1) no debe consultarse en la agenda
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Si la primera sala está ocupada devuelve BOOKED con la segunda (Camino 4)")
    void primeraSalaOcupada_reservaLaSegunda() {
        // Arrange
        BookingRequest request = new BookingRequest("4", "JUEVES", 20, false);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, true));
        rooms.add(new Room("A2", 30, true));

        when(schedule.isAvailable("A1", "JUEVES")).thenReturn(false);
        when(schedule.isAvailable("A2", "JUEVES")).thenReturn(true);

        // Act
        BookingResult result = service.assignRoom(request, rooms);

        // Assert
        assertEquals(BookingResult.BOOKED, result);
        verify(schedule).isAvailable("A1", "JUEVES");
        verify(schedule).isAvailable("A2", "JUEVES");
        verify(schedule).reserve("A2", "JUEVES", "4");
        verifyNoMoreInteractions(schedule);
        verifyNoInteractions(waitingList);
    }

    @Test
    @DisplayName("Si no hay salas disponibles y la solicitud admite espera, devuelve WAITLISTED (Camino 5)")
    void sinSalasYAdmiteEspera_devuelveWaitlisted() {
        // Arrange
        BookingRequest request = new BookingRequest("5", "VIERNES", 20, true);
        List<Room> rooms = new ArrayList<>();

        // Act
        BookingResult result = service.assignRoom(request, rooms);

        // Assert
        assertEquals(BookingResult.WAITLISTED, result);
        verify(waitingList).add("5", "VIERNES", 20);
        verifyNoMoreInteractions(waitingList);
        verifyNoInteractions(schedule);
    }

    @Test
    @DisplayName("Si no hay salas disponibles y la solicitud no admite espera, devuelve UNAVAILABLE (Camino 6)")
    void sinSalasYNoAdmiteEspera_devuelveUnavailable() {
        // Arrange
        BookingRequest request = new BookingRequest("6", "SABADETE", 20, false);
        List<Room> rooms = List.of();

        // Act
        BookingResult result = service.assignRoom(request, rooms);

        // Assert
        assertEquals(BookingResult.UNAVAILABLE, result);
        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Una solicitud nula lanza NullPointerException")
    void solicitudNula_lanzaNullPointerException() {
        // Arrange
        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, true));

        // Act y Assert
        assertThrows(NullPointerException.class, () -> service.assignRoom(null, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Una lista de salas nula lanza NullPointerException")
    void listaSalasNula_lanzaNullPointerException() {
        // Arrange
        BookingRequest request = new BookingRequest("7", "DOMINGO", 20, true);

        // Act y Assert
        assertThrows(NullPointerException.class, () -> service.assignRoom(request, null));

        verifyNoInteractions(schedule, waitingList);
    }

    @Test
    @DisplayName("Una solicitud con cero asistentes lanza IllegalArgumentException")
    void ceroAsistentes_lanzaIllegalArgumentException() {
        // Arrange
        BookingRequest request = new BookingRequest("8", "DOMINGUETE", 0, true);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, true));

        // Act y Assert
        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    @DisplayName("Una solicitud con identificador invalido lanza IllegalArgumentException")
    void identificadorInvalido_lanzaIllegalArgumentException(String id) {
        // Arrange
        BookingRequest request = new BookingRequest(id, "DOMINGUETE", 2, true);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, true));

        // Act y Assert
        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    @DisplayName("Una solicitud con un slot de tiempo invalido lanza IllegalArgumentException")
    void timeSlotInvalido_lanzaIllegalArgumentException(String slot) {
        // Arrange
        BookingRequest request = new BookingRequest("9", slot, 2, true);

        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("A1", 30, true));

        // Act y Assert
        assertThrows(IllegalArgumentException.class, () -> service.assignRoom(request, rooms));

        verifyNoInteractions(schedule, waitingList);
    }
}
