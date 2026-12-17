package es.upm.grise.profundizacion;

import java.util.List;
import java.util.Objects;

 /** 
 * Gestión de salas para actividades universitarias. Asigna una sala a una solicitud de reserva según el 
 * número de asistentes y la disponibilidad en la franja horaria solicitada.
 * Resumen de reglas (simplificado) 
 * - Valida los datos antes de utilizar la agenda o la lista de espera.
 * - Si la solicitud o la lista de salas es nula -> NullPointerException. Una lista de salas vacía es válida.
 * - Si hay menos de un asistente, o si el identificador de la solicitud
 *   o la franja horaria son nulos o están en blanco -> IllegalArgumentException
 * - Solo consulta la agenda para las salas que están en servicio y tienen aforo suficiente. Reserva la primera 
 *   de esas salas que esté libre en la franja solicitada y devuelve BOOKED
 * - Si no consigue reservar una sala y la solicitud admite espera, registra
 *   la solicitud en la lista de espera y devuelve WAITLISTED
 *   Si no admite espera, devuelve UNAVAILABLE
 **/

public class RoomBookingService {
    private final RoomSchedule schedule;
    private final WaitingList waitingList;

    public RoomBookingService(RoomSchedule schedule, WaitingList waitingList) {
        this.schedule = schedule;
        this.waitingList = waitingList;
    }

    public BookingResult assignRoom(BookingRequest request, List<Room> rooms) {
        validate(request, rooms);                                          // nodo 1

        for (Room room : rooms) {                                          // nodo 2 (¿queda alguna sala?)
            if (!room.inService()) {                                       // nodo 3
                continue;                                                  // nodo 4
            }
            if (room.capacity() < request.attendees()) {                   // nodo 5
                continue;                                                  // nodo 6
            }
            if (schedule.isAvailable(room.id(), request.timeSlot())) {     // nodo 7
                schedule.reserve(room.id(), request.timeSlot(), request.id()); // nodo 8
                return BookingResult.BOOKED;                               // nodo 8
            }
        }

        if (request.acceptsWaitingList()) {                                // nodo 9
            waitingList.add(request.id(), request.timeSlot(), request.attendees()); // nodo 10
            return BookingResult.WAITLISTED;                               // nodo 10
        }
        return BookingResult.UNAVAILABLE;                                  // nodo 11
    }                                                                      // nodo 12 (salida)

    private void validate(BookingRequest request, List<Room> rooms) {
        Objects.requireNonNull(request, "request is required");
        Objects.requireNonNull(rooms, "rooms are required");

        if (request.attendees() < 1) {
            throw new IllegalArgumentException("At least one attendee is required");
        }
        if (request.id() == null || request.id().isBlank()) {
            throw new IllegalArgumentException("A request identifier is required");
        }
        if (request.timeSlot() == null || request.timeSlot().isBlank()) {
            throw new IllegalArgumentException("A time slot is required");
        }
    }

    public enum BookingResult {
        BOOKED, WAITLISTED, UNAVAILABLE
    }

    public record BookingRequest(String id, String timeSlot, int attendees, boolean acceptsWaitingList) {}

    public record Room(String id, int capacity, boolean inService) {}

    public interface RoomSchedule {
        boolean isAvailable(String roomId, String timeSlot);
        void reserve(String roomId, String timeSlot, String requestId);
    }

    public interface WaitingList {
        void add(String requestId, String timeSlot, int attendees);
    }
}
