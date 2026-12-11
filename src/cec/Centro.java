package cec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Centro {
    final List<Expedicionario> personas = List.of(
        new Alpinista("A01", "Laia Rius"), new Medico("M01", "Nil Soler"),
        new Alpinista("A02", "Ona Vidal"));
    final Map<String, Expedicion> salidas = new LinkedHashMap<>();

    Centro() {
        Montana comapedrosa = new Montana("Comapedrosa");
        salidas.put("E01", new Expedicion("E01", comapedrosa));
        salidas.put("E02", new Expedicion("E02", comapedrosa));
    }

    Expedicionario persona(String id) {
        return personas.stream().filter(p -> p.id().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Persona desconocida."));
    }

    Expedicion expedicion(String id) {
        Expedicion e = salidas.get(id);
        if (e == null) throw new IllegalArgumentException("Expedición desconocida.");
        return e;
    }
}
