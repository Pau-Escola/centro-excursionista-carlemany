package cec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class Archivo {
    private final Path ruta;
    private final List<String> ordenes = new ArrayList<>();
    final Centro centro = new Centro();

    Archivo(Path ruta) throws IOException {
        this.ruta = ruta;
        if (Files.notExists(ruta)) return;
        for (String orden : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
            try {
                aplicar(orden);
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new IOException("Registro inválido: " + orden);
            }
            ordenes.add(orden);
        }
    }

    String ejecutar(String orden) throws IOException {
        String respuesta = aplicar(orden);
        ordenes.add(orden);
        Files.write(ruta, ordenes, StandardCharsets.UTF_8);
        return respuesta;
    }

    private String aplicar(String orden) {
        String[] p = orden.split(" ");
        if (p.length < 2) throw new IllegalArgumentException("Orden incompleta. Escribe AYUDA.");
        Expedicion e = centro.expedicion(p[1]);
        if (p[0].equals("ALTA") && p.length == 3) {
            e.inscribir(centro.persona(p[2]));
            return "Participación registrada.";
        }
        if (p[0].equals("CONFIRMAR") && p.length == 2) {
            return "Expedición confirmada con " + e.confirmar() + " participantes.";
        }
        if (p[0].equals("CIMA") && p.length == 4 && (p[3].equals("SI") || p[3].equals("NO"))) {
            e.registrarCima(p[2], p[3].equals("SI"));
            return "Resultado guardado en " + e.id() + ".";
        }
        throw new IllegalArgumentException("Orden o argumentos incorrectos. Escribe AYUDA.");
    }
}
