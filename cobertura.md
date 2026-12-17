# Informe de cobertura — `RoomBookingService.assignRoom`

- **MissedBranches:** **100 %** (10 de 10 ramas cubiertas).

## Análisis de ramas

- Los 6 caminos básicos independientes cubren ambas ramas (`true` y `false`) de todas las estructuras de control del método:
  - Bucle `for (Room room : rooms)` (línea 33): entrada al bucle (`true`) y salida al agotarse las salas o la lista de habitaciones esta vacía (`false`).
  - `if (!room.inService())` (línea 34): sala fuera de servicio (`true`) y sala en servicio (`false`).
  - `if (room.capacity() < request.attendees())` (línea 37): aforo insuficiente (`true`) y aforo suficiente (`false`).
  - `if (schedule.isAvailable(...))` (línea 40): sala disponible (`true`) y no disponible (`false`).
  - `if (request.acceptsWaitingList())` (línea 46): admite lista de espera (`true`) y no admite lista de espera (`false`).

## Ramas sin cubrir fuera de `assignRoom`

![Analisis Jacoco RoomBookingService](analisis_jacoco_RoomBookingService.png)

Aunque `assignRoom` alcanza el **100 %** de cobertura de ramas, `validate` (líneas 60 y 63) solo alcanza un **76 %**, ya que quedan **4 ramas sin cubrir**. Esto se debe a que las pruebas de entradas inválidas **solo cubrieron dos casos**, una **solicitud nula con una lista valida**  (`request == null`) y una **solicitud de cero asistentes con los demás datos validos** (`request.attendees() < 1`).

Como se observa en la imágen, quedan ramas sin cubrir en las líneas 61 y 64:

![Analisis Jacoco RoomBookingService.validate](analisis_jacoco_RoomBookingService.validate.png)
