package cec;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 1) { System.err.println("Uso: java -jar cec.jar [archivo-de-datos]"); return; }
        Path ruta = Path.of(args.length == 0 ? "cec-datos.txt" : args[0]).toAbsolutePath().normalize();
        try {
            Files.createDirectories(ruta.getParent());
            try (FileChannel canal = FileChannel.open(ruta.resolveSibling(ruta.getFileName() + ".lock"),
                     StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var bloqueo = canal.tryLock()) {
                if (bloqueo == null) throw new IOException("Otra instancia utiliza este archivo.");
                consola(new Archivo(ruta));
            }
        } catch (IOException e) {
            System.err.println("El programa se cierra. " + e.getMessage());
            System.exit(1);
        }
    }

    private static void ayuda(Centro c) {
        System.out.println("Expediciones de práctica: E01 y E02 · Comapedrosa");
        c.personas.forEach(p -> System.out.println(p.id() + " · " + p.nombre() + " · " + p.rol().etiqueta));
        System.out.println("ALTA <salida> <persona>   |   LISTA <salida>");
        System.out.println("CONFIRMAR <salida>        |   CIMA <salida> <persona> <SI/NO>");
        System.out.println("AYUDA                     |   SALIR");
    }

    private static void consola(Archivo archivo) throws IOException {
        var entrada = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.println("Centro Excursionista Carlemany · Registro de expediciones");
        ayuda(archivo.centro);
        while (true) {
            System.out.print("CEC> "); System.out.flush();
            String linea = entrada.readLine();
            if (linea == null) return;
            String orden = linea.strip().toUpperCase(Locale.ROOT).replaceAll("\\s+", " ");
            if (orden.isEmpty()) continue;
            if (orden.equals("SALIR")) return;
            if (orden.equals("AYUDA")) { ayuda(archivo.centro); continue; }
            try {
                String[] p = orden.split(" ");
                if (p.length == 2 && p[0].equals("LISTA")) {
                    Expedicion e = archivo.centro.expedicion(p[1]);
                    System.out.println(e.id() + " · " + e.montana().nombre() + " · " + (e.confirmada() ? "confirmada" : "abierta"));
                    if (e.participantes().isEmpty()) System.out.println("Sin participantes.");
                    for (Participacion part : e.participantes()) {
                        Expedicionario persona = part.persona();
                        System.out.println(persona.id() + " | " + persona.nombre() + " | " + persona.rol().etiqueta + " | " + part.resultado().etiqueta);
                    }
                } else {
                    System.out.println(archivo.ejecutar(orden));
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Operación rechazada. " + e.getMessage());
            }
        }
    }
}
