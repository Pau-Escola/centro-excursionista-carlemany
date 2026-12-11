package cec;

abstract class Expedicionario {
    private final String id;
    private final String nombre;

    Expedicionario(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    String id() { return id; }
    String nombre() { return nombre; }
    abstract Rol rol();
    abstract boolean puedeHacerCima();
}
