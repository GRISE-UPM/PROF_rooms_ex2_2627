package es.upm.grise.profundizacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import es.upm.grise.profundizacion.RoomBookingService.*;

class RoomBookingServiceTest {

    private final RoomSchedule agenda = mock(RoomSchedule.class);
    private final WaitingList listaEspera = mock(WaitingList.class);
    private final RoomBookingService service = new RoomBookingService(agenda, listaEspera);

    // Camino1: 1 -> 2 -> 9 -> 11 -> 12
    @Test
    void sinSalasYNoAceptaEspera() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 10, false);

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(solicitud, List.of()));
        verifyNoInteractions(agenda, listaEspera);
    }

    // Camino2: 1 -> 2 -> 9 -> 10 -> 12
    @Test
    void sinSalasYAceptaEspera() {
        BookingRequest solicitud = new BookingRequest("R3", "09:00", 1, true);

        assertEquals(BookingResult.WAITLISTED, service.assignRoom(solicitud, List.of()));
        verifyNoInteractions(agenda);
        verify(listaEspera).add("R3", "09:00", 1);
        verifyNoMoreInteractions(listaEspera);
    }

    // Camino 3: 1 -> 2 -> 3 -> 4 -> 2 -> 9 -> 11 -> 12
    @Test
    void descartaLaUnicaSalaPorEstarFueraDeServicio() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 10, false);
        List<Room> salas = List.of(new Room("A1", 20, false));

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(solicitud, salas));
        verifyNoInteractions(agenda, listaEspera);
    }

    // Camino4: 1 -> 2 -> 3 -> 5 -> 6 -> 2 -> 9 -> 11 -> 12
    @Test
    void descartaLaUnicaSalaPorFaltaDeAforo() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 10, false);
        List<Room> salas = List.of(new Room("A1", 9, true));

        assertEquals(BookingResult.UNAVAILABLE, service.assignRoom(solicitud, salas));
        verifyNoInteractions(agenda, listaEspera);
    }

    // Camino5: 1 -> 2 -> 3 -> 5 -> 7 -> 2 -> 9 -> 10 -> 12
    @Test
    void registraEnListaDeEsperaSiLaSalaEstaOcupada() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 10, true);
        List<Room> salas = List.of(new Room("A1", 20, true));
        when(agenda.isAvailable("A1", "10:00")).thenReturn(false);

        assertEquals(BookingResult.WAITLISTED, service.assignRoom(solicitud, salas));
        verify(agenda).isAvailable("A1", "10:00");
        verify(listaEspera).add("R1", "10:00", 10);
        verifyNoMoreInteractions(agenda, listaEspera);
    }

    // Camino 6: 1 -> 2 -> 3 -> 5 -> 7 -> 8 -> 12
    @Test
    void reservaLaPrimeraSalaConAforoJusto() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 10, true);
        List<Room> salas = List.of(new Room("A1", 10, true), new Room("A2", 20, true));
        when(agenda.isAvailable("A1", "10:00")).thenReturn(true);

        assertEquals(BookingResult.BOOKED, service.assignRoom(solicitud, salas));
        verify(agenda).isAvailable("A1", "10:00");
        verify(agenda).reserve("A1", "10:00", "R1");
        verifyNoMoreInteractions(agenda);
        verifyNoInteractions(listaEspera);
    }

    // Entradas inválidas, las dos que se piden en Moodle:
    @Test
    void rechazaSolicitudNula() {
        List<Room> salas = List.of(new Room("A1", 20, true));

        assertThrowsExactly(NullPointerException.class, () -> service.assignRoom(null, salas));
        verifyNoInteractions(agenda, listaEspera);
    }

    @Test
    void rechazaListaDeSalasNula() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 10, true);

        assertThrowsExactly(NullPointerException.class, () -> service.assignRoom(solicitud, null));
        verifyNoInteractions(agenda, listaEspera);
    }

    // Pruebas extrs para alcanzar el 100% de cobertura en las ramas, las pongo
    // porque en el enunciado en Moodle no dice nada de que no se puedan poner pruebas adicionales para
    // llegar al 100% de cobertura:
    @Test
    void reservaLaPrimeraSalaLibreTrasDescartarOtras() {
        BookingRequest solicitud = new BookingRequest("R2", "11:00", 10, true);
        List<Room> salas = List.of(
                new Room("A1", 20, false),
                new Room("A2", 9, true),
                new Room("A3", 15, true),
                new Room("A4", 12, true),
                new Room("A5", 20, true));
        when(agenda.isAvailable("A3", "11:00")).thenReturn(false);
        when(agenda.isAvailable("A4", "11:00")).thenReturn(true);

        assertEquals(BookingResult.BOOKED, service.assignRoom(solicitud, salas));
        verify(agenda).isAvailable("A3", "11:00");
        verify(agenda).isAvailable("A4", "11:00");
        verify(agenda).reserve("A4", "11:00", "R2");
        verifyNoMoreInteractions(agenda);
        verifyNoInteractions(listaEspera);
    }

    @Test
    void rechazaCeroAsistentes() {
        BookingRequest solicitud = new BookingRequest("R1", "10:00", 0, true);
        List<Room> salas = List.of(new Room("A1", 20, true));

        assertThrowsExactly(IllegalArgumentException.class, () -> service.assignRoom(solicitud, salas));
        verifyNoInteractions(agenda, listaEspera);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rechazaIdentificadorNuloOEnBlanco(String id) {
        BookingRequest solicitud = new BookingRequest(id, "10:00", 10, true);
        List<Room> salas = List.of(new Room("A1", 20, true));

        assertThrowsExactly(IllegalArgumentException.class, () -> service.assignRoom(solicitud, salas));
        verifyNoInteractions(agenda, listaEspera);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rechazaFranjaHorariaNulaOEnBlanco(String franja) {
        BookingRequest solicitud = new BookingRequest("R1", franja, 10, true);
        List<Room> salas = List.of(new Room("A1", 20, true));

        assertThrowsExactly(IllegalArgumentException.class, () -> service.assignRoom(solicitud, salas));
        verifyNoInteractions(agenda, listaEspera);
    }
}
