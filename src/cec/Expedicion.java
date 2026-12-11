package cec;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class Expedicion {
    private final String id;
    private final Montana montana;
    private final Map<String, Participacion> inscripciones = new LinkedHashMap<>();
    private boolean confirmada;

    Expedicion(String id, Montana montana) {
        this.id = Objects.requireNonNull(id);
        this.montana = Objects.requireNonNull(montana);
    }

    String id() { return id; }
    Montana montana() { return montana; }
    boolean confirmada() { return confirmada; }
    Collection<Participacion> participantes() { return List.copyOf(inscripciones.values()); }
    boolean participa(Expedicionario persona) { return inscripciones.containsKey(persona.id()); }

    void inscribir(Expedicionario persona) {
        if (confirmada) throw new IllegalStateException("La lista ya está confirmada.");
        if (participa(persona)) {
            throw new IllegalStateException("Esta persona ya figura en la expedición.");
        }
        inscripciones.put(persona.id(), new Participacion(persona));
    }

    private boolean incluye(Rol rol) {
        return inscripciones.values().stream().anyMatch(p -> p.persona().rol() == rol);
    }

    /**
     * PRE: lista abierta con al menos un alpinista y un médico.
     * POST: la expedición queda confirmada y conserva personas y resultados.
     * RETURN: el número de participantes en la expedición confirmada.
     * Si falla una precondición se lanza IllegalStateException sin modificar el estado.
     */
    int confirmar() {
        if (confirmada) throw new IllegalStateException("La expedición ya está confirmada.");
        if (!incluye(Rol.ALPINISTA) || !incluye(Rol.MEDICO)) {
            throw new IllegalStateException("Se necesita al menos un alpinista y un médico.");
        }
        confirmada = true;
        return inscripciones.size();
    }

    void registrarCima(String idPersona, boolean alcanzada) {
        if (!confirmada) throw new IllegalStateException("Primero confirma la expedición.");
        Participacion participante = inscripciones.get(idPersona);
        if (participante == null) throw new IllegalArgumentException("La persona no participa en esta salida.");
        participante.registrarCima(alcanzada);
    }
}
