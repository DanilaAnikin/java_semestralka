package cz.vse.prehled.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class TymovyUkol extends StudijniPolozka {

    private final ClenTymu odpovedny;
    private final List<Prispevek> prispevky = new ArrayList<>();

    public TymovyUkol(int cislo, String nazev, LocalDate termin, ClenTymu odpovedny) {
        super(cislo, nazev, termin);
        if (odpovedny == null) {
            throw new IllegalArgumentException("Odpovědný člen je povinný.");
        }
        this.odpovedny = odpovedny;
    }

    @Override
    public String getTyp() {
        return "Týmový úkol";
    }

    public ClenTymu getOdpovedny() {
        return odpovedny;
    }

    public List<Prispevek> getPrispevky() {
        return Collections.unmodifiableList(prispevky);
    }

    public Optional<Prispevek> getPosledniPrispevek() {
        if (prispevky.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(prispevky.get(prispevky.size() - 1));
    }

    public void pridejPrispevek(Prispevek prispevek) {
        if (prispevek == null) {
            throw new IllegalArgumentException("Příspěvek je povinný.");
        }
        if (isHotova()) {
            throw new IllegalStateException("Úkol je hotový, příspěvek už nelze přidat.");
        }
        prispevky.add(prispevek);
    }
}
