package cec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        Path ruta = Path.of(args.length == 0 ? "cec-datos.txt" : args[0]);
        try {
            consola(new Archivo(ruta));
        } catch (IOException e) {
            System.err.println("El programa se cierra. " + e.getMessage());
            System.exit(1);
        }
    }

    private static void consola(Archivo archivo) throws IOException {
        Centro centro = archivo.centro;
        Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("Centro Excursionista Carlemany · Registro de expediciones");
        ayuda(centro);
        while (true) {
            System.out.print("CEC> ");
            if (!entrada.hasNextLine()) return;
            String orden = entrada.nextLine().trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", " ");
            if (orden.isEmpty()) continue;
            if (orden.equals("SALIR")) return;
            String[] p = orden.split(" ");
            try {
                if (orden.equals("AYUDA")) ayuda(centro);
                else if (p[0].equals("LISTA") && p.length == 2) lista(centro.expedicion(p[1]));
                else if (p[0].equals("CIMAS") && p.length == 2) cimas(centro, centro.montana(p[1]));
                else if (p[0].equals("HISTORIAL") && p.length == 2) historial(centro, centro.persona(p[1]));
                else System.out.println(archivo.ejecutar(orden));
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Operación rechazada. " + e.getMessage());
            }
        }
    }

    private static void ayuda(Centro centro) {
        for (Montana m : centro.montanas) System.out.println(m.id() + " · " + m.nombre());
        for (Expedicion e : centro.salidas.values()) System.out.println(e.id() + " · " + e.montana().nombre());
        for (Expedicionario p : centro.personas) System.out.println(p.id() + " · " + p.nombre() + " · " + p.rol().etiqueta);
        System.out.println("ALTA <salida> <persona>   |   LISTA <salida>");
        System.out.println("CONFIRMAR <salida>        |   CIMA <salida> <persona> <SI/NO>");
        System.out.println("CIMAS <montaña>           |   HISTORIAL <persona>");
        System.out.println("AYUDA                     |   SALIR");
    }

    private static void lista(Expedicion e) {
        System.out.println(e.id() + " · " + e.montana().nombre() + " · " + (e.confirmada() ? "confirmada" : "abierta"));
        if (e.participantes().isEmpty()) System.out.println("Sin participantes.");
        for (Participacion part : e.participantes()) {
            Expedicionario persona = part.persona();
            System.out.println(persona.id() + " | " + persona.nombre() + " | " + persona.rol().etiqueta + " | " + part.resultado().etiqueta);
        }
    }

    private static void cimas(Centro centro, Montana montana) {
        List<Expedicionario> alpinistas = centro.cimas(montana);
        System.out.println("Cimas en " + montana.nombre() + ":");
        if (alpinistas.isEmpty()) System.out.println("Nadie ha alcanzado la cima todavía.");
        for (Expedicionario a : alpinistas) System.out.println(a.id() + " | " + a.nombre());
    }

    private static void historial(Centro centro, Expedicionario persona) {
        List<Expedicion> expediciones = centro.historial(persona);
        System.out.println("Historial de " + persona.nombre() + ":");
        if (expediciones.isEmpty()) System.out.println("Sin participaciones.");
        for (Expedicion e : expediciones) System.out.println(e.id() + " | " + e.montana().nombre());
    }
}
