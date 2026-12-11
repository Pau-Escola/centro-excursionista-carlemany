package cec;

enum Resultado {
    PENDIENTE("pendiente"), CIMA("cima alcanzada"), SIN_CIMA("sin cima"), NO_APLICA("no aplica");
    final String etiqueta;
    Resultado(String etiqueta) { this.etiqueta = etiqueta; }
}
