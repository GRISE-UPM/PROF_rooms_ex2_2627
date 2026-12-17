# Cobertura de ramas de `assignRoom`

- **Cobertura de ramas del paquete (`PROF_rooms_ex2_2627`):** **80 %** (16 de 20 ramas cubiertas; 4 ramas sin cubrir)

## Ramas sin cubrir

En el método `assignRoom` **no ha quedado ninguna rama sin cubrir (100 %)**: las 8 pruebas ejecutadas (los 6 caminos básicos y las 2 entradas inválidas) ejercitan todas las decisiones del bucle `for` y de los bloques `if` (`!room.inService()`, `room.capacity() < request.attendees()`, `schedule.isAvailable(...)` y `request.acceptsWaitingList()`).

Las **4 ramas sin cubrir** que muestra el informe general de JaCoCo (4 de 20) corresponden al método privado `validate`, porque en las pruebas solo se pidieron dos entradas inválidas (`request == null` y `attendees < 1`), dejando sin evaluar:

1. `request.id() == null` (rama `true`)
2. `request.id().isBlank()` (rama `true`)
3. `request.timeSlot() == null` (rama `true`)
4. `request.timeSlot().isBlank()` (rama `true`)
