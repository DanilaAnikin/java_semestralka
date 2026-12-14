package cz.vse.prehled.logika;

import cz.vse.prehled.model.PracovniTym;

import java.util.Collection;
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

    public PracovniTym obnov(String kod, String cil, Collection<Integer> cislaClenu) {
        String normalizovany = normalizujKod(kod);
        int poradi = poradiKodu(normalizovany);
        if (tymy.containsKey(normalizovany)) {
            throw new IllegalArgumentException("Tým " + normalizovany + " už existuje.");
        }
        PracovniTym tym = new PracovniTym(normalizovany, cil);
        if (cislaClenu != null) {
            for (Integer cislo : cislaClenu) {
                if (cislo == null) {
                    throw new IllegalArgumentException("Číslo člena je povinné.");
                }
                tym.pridejClena(cislo);
            }
        }
        tymy.put(normalizovany, tym);
        dalsiPoradi = Math.max(dalsiPoradi, poradi + 1);
        return tym;
    }

    public int getDalsiPoradi() {
        return dalsiPoradi;
    }

    public void nastavDalsiPoradi(int dalsiPoradi) {
        int minimum = tymy.keySet().stream()
                .mapToInt(EvidenceTymu::poradiKodu)
                .max()
                .orElse(0) + 1;
        if (dalsiPoradi < minimum) {
            throw new IllegalArgumentException("Další pořadí týmu musí být alespoň " + minimum + ".");
        }
        this.dalsiPoradi = dalsiPoradi;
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

    public static int poradiKodu(String kod) {
        if (kod == null || kod.isEmpty()) {
            throw new IllegalArgumentException("Neplatný kód týmu.");
        }
        int vysledek = 0;
        for (int i = 0; i < kod.length(); i++) {
            char znak = kod.charAt(i);
            if (znak < 'A' || znak > 'Z') {
                throw new IllegalArgumentException("Neplatný kód týmu.");
            }
            try {
                vysledek = Math.addExact(Math.multiplyExact(vysledek, 26), znak - 'A' + 1);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("Neplatný kód týmu.");
            }
        }
        return vysledek;
    }

    private static String normalizujKod(String kod) {
        if (kod == null || kod.isBlank()) {
            throw new IllegalArgumentException("Kód týmu je povinný.");
        }
        return kod.trim().toUpperCase();
    }
}
