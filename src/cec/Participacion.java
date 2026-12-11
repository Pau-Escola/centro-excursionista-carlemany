package cec;

import java.util.Objects;

final class Participacion {
    private final Expedicionario persona;
    private Resultado resultado;

    Participacion(Expedicionario persona) {
        this.persona = Objects.requireNonNull(persona);
        resultado = persona.rol() == Rol.ALPINISTA ? Resultado.PENDIENTE : Resultado.NO_APLICA;
    }

    Expedicionario persona() { return persona; }
    Resultado resultado() { return resultado; }

    void registrarCima(boolean alcanzada) {
        if (persona.rol() != Rol.ALPINISTA) {
            throw new IllegalStateException("El resultado de cima corresponde al alpinista.");
        }
        resultado = alcanzada ? Resultado.CIMA : Resultado.SIN_CIMA;
    }
}
