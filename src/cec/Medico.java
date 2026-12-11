package cec;

final class Medico extends Expedicionario {
    Medico(String id, String nombre) { super(id, nombre); }
    @Override Rol rol() { return Rol.MEDICO; }
    @Override boolean puedeHacerCima() { return false; }
}
