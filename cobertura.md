# Cobertura de `assignRoom`

Informe generado con `mvn clean test` (JaCoCo 0.8.14). Se abre en `target/site/jacoco/index.html`.

**Cobertura de ramas de `assignRoom`: 100 % (10 de 10 ramas).**

| Decisión | Nodo | Ramas cubiertas | Rama verdadera | Rama falsa |
|---|---|---|---|---|
| `for (Room room : rooms)` | 2 | 2 de 2 | C3, C4, C5, C6 | C1, C2, C4, C5, C6 |
| `!room.inService()` | 3 | 2 de 2 | C4 | C3, C5, C6 |
| `room.capacity() < request.attendees()` | 5 | 2 de 2 | C5 | C3, C6 |
| `schedule.isAvailable(...)` | 7 | 2 de 2 | C3 | C6 |
| `request.acceptsWaitingList()` | 9 | 2 de 2 | C2 | C1, C4, C5, C6 |

No queda ninguna rama de `assignRoom` sin cubrir. También están cubiertas todas sus líneas (14 de 14), y la
complejidad que calcula JaCoCo para el método es 6, la misma que sale del grafo de flujo.

La clase `RoomBookingService` completa se queda en el 80 % de ramas (16 de 20). Las 4 que faltan están en el método
privado `validate`, en las líneas 60 y 63: identificador nulo, identificador en blanco, franja nula y franja en
blanco. Ningún test pasa esos datos, porque las dos entradas inválidas que pedía el enunciado son la solicitud nula y
los cero asistentes.
