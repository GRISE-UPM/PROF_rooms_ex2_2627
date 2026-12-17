# Cobertura de ramas — RoomBookingService.assignRoom

## Informe generado con JaCoCo 0.8.14 (`mvn clean test`, `target/site/jacoco/index.html`).

Cobertura de ramas de `assignRoom`: 100 % (10 de 10 ramas, 0 sin cubrir).

Las pruebas de los 6 caminos básicos recorren las dos salidas de cada decisión:

| Decisión (nodo) | Rama verdadera | Rama falsa |
|---|---|---|
| `for` quedan salas (2) | C3, C4, C5, C6 | C1, C2 |
| `!room.inService()` (3) | C3 | C4, C5, C6 |
| `capacity < attendees` (4) | C4 | C5, C6 |
| `schedule.isAvailable(...)` (5) | C5 | C6 |
| `acceptsWaitingList()` (7) | C2 | C1, C3, C4, C6 |

Como la cobertura es del 100 %, no queda ninguna rama sin cubrir.
