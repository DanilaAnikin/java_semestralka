package cz.vse.prehled.logika;

import cz.vse.prehled.model.PracovniTym;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EvidenceTymu {

    private final Map<String, PracovniTym> tymy = new LinkedHashMap<>();
    private int dalsiPoradi = 1;

    public PracovniTym vytvor(String cil) {
        String kod = generujKod(dalsiPoradi);
        PracovniTym tym = new PracovniTym(kod, cil);
        tymy.put(kod, tym);
        dalsiPoradi++;
        return tym;
    }

    public List<PracovniTym> getVsichni() {
        return List.copyOf(tymy.values());
    }

    public PracovniTym najdi(String kod) {
        String normalizovany = normalizujKod(kod);
        PracovniTym tym = tymy.get(normalizovany);
        if (tym == null) {
            throw new IllegalArgumentException("Tým s tímto kódem neexistuje.");
        }
        return tym;
    }

    public void pridejClena(String kodTymu, int cisloClena, EvidenceClenu evidenceClenu) {
        PracovniTym tym = najdi(kodTymu);
        evidenceClenu.najdi(cisloClena);
        tym.pridejClena(cisloClena);
    }

    public void odeberClena(String kodTymu, int cisloClena) {
        PracovniTym tym = najdi(kodTymu);
        tym.odeberClena(cisloClena);
    }

    public List<PracovniTym> tymyClena(int cisloClena) {
        return tymy.values().stream()
                .filter(tym -> tym.obsahujeClena(cisloClena))
                .toList();
    }

    public void odeberClenaZeVsechTymu(int cisloClena) {
        for (PracovniTym tym : tymy.values()) {
            tym.odeberClenaPokudJeVTymu(cisloClena);
        }
    }

    public PracovniTym odstran(String kod) {
        String normalizovany = normalizujKod(kod);
        PracovniTym odstraneny = tymy.remove(normalizovany);
        if (odstraneny == null) {
            throw new IllegalArgumentException("Tým s tímto kódem neexistuje.");
        }
        return odstraneny;
    }

    public static String generujKod(int poradi) {
        if (poradi <= 0) {
            throw new IllegalArgumentException("Pořadí týmu musí být kladné.");
        }
        StringBuilder kod = new StringBuilder();
        int n = poradi;
        while (n > 0) {
            n--;
            kod.append((char) ('A' + (n % 26)));
            n /= 26;
        }
        return kod.reverse().toString();
    }

    private static String normalizujKod(String kod) {
        if (kod == null || kod.isBlank()) {
            throw new IllegalArgumentException("Kód týmu je povinný.");
        }
        return kod.trim().toUpperCase();
    }
}
