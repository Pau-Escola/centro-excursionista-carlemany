package cec;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Centro {
    final List<Montana> montanas = List.of(
        new Montana("MT1", "Comapedrosa"), new Montana("MT2", "Pica d'Estats"));
    final List<Expedicionario> personas = List.of(
        new Alpinista("A01", "Laia Rius"), new Medico("M01", "Nil Soler"),
        new Alpinista("A02", "Ona Vidal"));
    final Map<String, Expedicion> salidas = new LinkedHashMap<>();

    Centro() {
        salidas.put("E01", new Expedicion("E01", montana("MT1")));
        salidas.put("E02", new Expedicion("E02", montana("MT1")));
        salidas.put("E03", new Expedicion("E03", montana("MT2")));
    }

    Montana montana(String id) {
        for (Montana m : montanas) {
            if (m.id().equals(id)) return m;
        }
        throw new IllegalArgumentException("Montaña desconocida.");
    }

    Expedicionario persona(String id) {
        for (Expedicionario p : personas) {
            if (p.id().equals(id)) return p;
        }
        throw new IllegalArgumentException("Persona desconocida.");
    }

    Expedicion expedicion(String id) {
        Expedicion e = salidas.get(id);
        if (e == null) throw new IllegalArgumentException("Expedición desconocida.");
        return e;
    }

    List<Expedicionario> cimas(Montana montana) {
        List<Expedicionario> alpinistas = new ArrayList<>();
        for (Expedicion e : salidas.values()) {
            if (!e.montana().equals(montana)) continue;
            for (Participacion p : e.participantes()) {
                if (p.resultado() == Resultado.CIMA && !alpinistas.contains(p.persona())) {
                    alpinistas.add(p.persona());
                }
            }
        }
        return alpinistas;
    }

    List<Expedicion> historial(Expedicionario persona) {
        List<Expedicion> expediciones = new ArrayList<>();
        for (Expedicion e : salidas.values()) {
            if (e.participa(persona)) expediciones.add(e);
        }
        return expediciones;
    }
}
