package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EvidencePolozek {

    private final List<StudijniPolozka> polozky = new ArrayList<>();
    private int dalsiCislo = 1;

    public Zkouska pridejZkousku(String nazev, LocalDate termin) {
        Zkouska zkouska = new Zkouska(dalsiCislo, orizni(nazev), termin);
        ulozPolozku(zkouska);
        return zkouska;
    }

    public OsobniUkol pridejOsobniUkol(String nazev, LocalDate termin) {
        OsobniUkol ukol = new OsobniUkol(dalsiCislo, orizni(nazev), termin);
        ulozPolozku(ukol);
        return ukol;
    }

    public TymovyUkol pridejTymovyUkol(String nazev, LocalDate termin, ClenTymu odpovedny) {
        TymovyUkol ukol = new TymovyUkol(dalsiCislo, orizni(nazev), termin, odpovedny);
        ulozPolozku(ukol);
        return ukol;
    }

    public StudijniPolozka najdi(int cislo) {
        return polozky.stream()
                .filter(polozka -> polozka.getCislo() == cislo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Položka s tímto číslem neexistuje."));
    }

    public List<StudijniPolozka> getVsechny() {
        return polozky.stream()
                .sorted(Comparator.comparingInt(StudijniPolozka::getCislo))
                .toList();
    }

    private void ulozPolozku(StudijniPolozka polozka) {
        polozky.add(polozka);
        dalsiCislo++;
    }

    private static String orizni(String text) {
        return text == null ? null : text.trim();
    }
}
