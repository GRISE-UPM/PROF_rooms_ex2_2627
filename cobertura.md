93% de cobertura    4 ramas sin cubrir de 20


falta cubrir los ifs de validate()


if (request.id() == null || request.id().isBlank()) {
    throw new IllegalArgumentException("A request identifier is required");
}


if (request.timeSlot() == null || request.timeSlot().isBlank()) {
    throw new IllegalArgumentException("A time slot is required");
}
