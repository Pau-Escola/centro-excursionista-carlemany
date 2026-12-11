package cec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

// Eventos de consola reproducibles; el fichero solo contiene identificadores del catálogo de prueba.
final class Archivo {
    private final Path ruta;
    private final List<String> eventos = new ArrayList<>();
    final Centro centro = new Centro();

    Archivo(Path ruta) throws IOException {
        this.ruta = ruta;
        if (Files.notExists(ruta)) return;
        for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
            try {
                aplicar(linea);
                eventos.add(linea);
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new IOException("Registro inválido en la línea " + (eventos.size() + 1), e);
            }
        }
    }

    String ejecutar(String evento) throws IOException {
        String respuesta = aplicar(evento);
        eventos.add(evento);
        Path temporal = Files.createTempFile(ruta.getParent(), "cec-", ".tmp");
        try {
            Files.write(temporal, eventos, StandardCharsets.UTF_8);
            Files.move(temporal, ruta, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
        return respuesta;
    }

    private String aplicar(String evento) {
        String[] p = evento.split(" ", -1);
        if (p.length < 2) throw new IllegalArgumentException("Falta el identificador de expedición.");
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
