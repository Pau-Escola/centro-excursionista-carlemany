package cec;

final class Alpinista extends Expedicionario {
    Alpinista(String id, String nombre) { super(id, nombre); }
    @Override Rol rol() { return Rol.ALPINISTA; }
    @Override boolean puedeHacerCima() { return true; }
}
