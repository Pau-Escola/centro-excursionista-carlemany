package cec;

import java.util.List;

public final class PruebaDominio {
    private static void exigir(boolean condicion, String caso) {
        if (!condicion) throw new AssertionError(caso);
    }
    private static void rechaza(Runnable paso) {
        try {
            paso.run();
        } catch (IllegalStateException | IllegalArgumentException esperado) {
            return;
        }
        throw new AssertionError("Se esperaba un rechazo.");
    }
    public static void main(String[] args) {
        Centro c = new Centro();
        Expedicion e = c.expedicion("E01");
        Expedicion otra = c.expedicion("E02");
        rechaza(e::confirmar);
        e.inscribir(c.persona("A01"));
        rechaza(() -> e.inscribir(c.persona("A01")));
        rechaza(e::confirmar);
        exigir(!e.confirmada(), "fallo sin cambio de estado");
        e.inscribir(c.persona("M01"));
        var antes = List.copyOf(e.participantes());
        exigir(e.confirmar() == 2 && e.confirmada(), "retorno y estado");
        exigir(antes.equals(List.copyOf(e.participantes())), "conservación de la lista");
        rechaza(e::confirmar);
        rechaza(() -> e.inscribir(c.persona("A02")));
        rechaza(() -> e.registrarCima("A02", true));
        rechaza(() -> e.registrarCima("M01", true));
        e.registrarCima("A01", true);
        otra.inscribir(c.persona("M01"));
        rechaza(otra::confirmar);
        otra.inscribir(c.persona("A01"));
        otra.confirmar();
        otra.registrarCima("A01", false);
        exigir(antes.get(0).resultado() == Resultado.CIMA, "cima en E01");
        exigir(antes.get(1).resultado() == Resultado.NO_APLICA, "médico");
        exigir(otra.participantes().stream().anyMatch(p -> p.resultado() == Resultado.SIN_CIMA), "aislamiento de E02");
        exigir(c.cimas(c.montana("MT1")).equals(List.of(c.persona("A01"))), "cimas por montaña");
        exigir(c.cimas(c.montana("MT2")).isEmpty(), "montaña sin cimas");
        exigir(c.historial(c.persona("M01")).equals(List.of(e, otra)), "historial del médico");
        exigir(c.historial(c.persona("A02")).isEmpty(), "historial vacío");
        System.out.println("Pruebas de dominio superadas.");
    }
}
