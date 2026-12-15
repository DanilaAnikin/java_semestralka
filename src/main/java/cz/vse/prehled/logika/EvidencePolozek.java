package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.Prispevek;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class EvidencePolozek {

    private static final Comparator<StudijniPolozka> PODLE_TERMINU =
            Comparator.comparing(StudijniPolozka::getTermin).thenComparingInt(StudijniPolozka::getCislo);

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

    public TymovyUkol najdiOtevrenyTymovyUkol(int cislo) {
        StudijniPolozka polozka = najdi(cislo);
        if (!(polozka instanceof TymovyUkol ukol)) {
            throw new IllegalArgumentException("Položka #" + polozka.getCislo() + " není týmový úkol.");
        }
        if (ukol.isHotova()) {
            throw new IllegalArgumentException("Úkol #" + ukol.getCislo() + " je už hotový.");
        }
        return ukol;
    }

    public StudijniPolozka oznacHotovou(int cislo) {
        StudijniPolozka polozka = najdi(cislo);
        if (polozka.isHotova()) {
            throw new IllegalArgumentException("Položka už je hotová.");
        }
        polozka.oznacJakoHotovou();
        return polozka;
    }

    public Prispevek pridejPrispevek(int cisloUkolu, ClenTymu autor, LocalDate datum, String popis) {
        TymovyUkol ukol = najdiOtevrenyTymovyUkol(cisloUkolu);
        Prispevek prispevek = new Prispevek(autor, datum, orizni(popis));
        ukol.pridejPrispevek(prispevek);
        return prispevek;
    }

    public List<StudijniPolozka> getVsechny() {
        return polozky.stream()
                .sorted(Comparator.comparingInt(StudijniPolozka::getCislo))
                .toList();
    }

    public List<StudijniPolozka> getOtevrene() {
        return vyber(polozka -> !polozka.isHotova());
    }

    public List<StudijniPolozka> getHotove() {
        return vyber(StudijniPolozka::isHotova);
    }

    public List<TymovyUkol> getOtevreneTymoveUkoly() {
        return getOtevrene().stream()
                .filter(TymovyUkol.class::isInstance)
                .map(TymovyUkol.class::cast)
                .toList();
    }

    public boolean jeClenVyuzity(int cisloClena) {
        return polozky.stream()
                .filter(TymovyUkol.class::isInstance)
                .map(TymovyUkol.class::cast)
                .anyMatch(ukol -> ukol.getOdpovedny().getCislo() == cisloClena
                        || ukol.getPrispevky().stream()
                        .anyMatch(prispevek -> prispevek.getAutor().getCislo() == cisloClena));
    }

    public void obnov(StudijniPolozka polozka) {
        if (polozka == null) {
            throw new IllegalArgumentException("Položka je povinná.");
        }
        boolean existuje = polozky.stream()
                .anyMatch(existujici -> existujici.getCislo() == polozka.getCislo());
        if (existuje) {
            throw new IllegalArgumentException("Položka #" + polozka.getCislo() + " už existuje.");
        }
        polozky.add(polozka);
        dalsiCislo = Math.max(dalsiCislo, polozka.getCislo() + 1);
    }

    public int getDalsiCislo() {
        return dalsiCislo;
    }

    public void nastavDalsiCislo(int dalsiCislo) {
        int minimum = polozky.stream()
                .mapToInt(StudijniPolozka::getCislo)
                .max()
                .orElse(0) + 1;
        if (dalsiCislo < minimum) {
            throw new IllegalArgumentException("Další číslo položky musí být alespoň " + minimum + ".");
        }
        this.dalsiCislo = dalsiCislo;
    }

    private List<StudijniPolozka> vyber(Predicate<StudijniPolozka> podminka) {
        return polozky.stream()
                .filter(podminka)
                .sorted(PODLE_TERMINU)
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
