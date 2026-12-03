package cz.vse.prehled.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public abstract class StudijniPolozka {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final int cislo;
    private final String nazev;
    private final LocalDate termin;
    private boolean hotova;

    public StudijniPolozka(int cislo, String nazev, LocalDate termin) {
        if (cislo <= 0) {
            throw new IllegalArgumentException("Číslo položky musí být kladné.");
        }
        if (nazev == null || nazev.isBlank()) {
            throw new IllegalArgumentException("Název je povinný.");
        }
        if (termin == null) {
            throw new IllegalArgumentException("Termín je povinný.");
        }
        this.cislo = cislo;
        this.nazev = nazev;
        this.termin = termin;
        this.hotova = false;
    }

    public int getCislo() {
        return cislo;
    }

    public String getNazev() {
        return nazev;
    }

    public LocalDate getTermin() {
        return termin;
    }

    public boolean isHotova() {
        return hotova;
    }

    public void oznacJakoHotovou() {
        if (hotova) {
            throw new IllegalStateException("Položka už je hotová.");
        }
        hotova = true;
    }

    public abstract String getTyp();

    @Override
    public String toString() {
        return "#" + cislo + " " + getTyp() + " | " + nazev + " | " + termin.format(FORMAT);
    }
}
