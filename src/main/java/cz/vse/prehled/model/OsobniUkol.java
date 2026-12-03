package cz.vse.prehled.model;

import java.time.LocalDate;

public class OsobniUkol extends StudijniPolozka {

    public OsobniUkol(int cislo, String nazev, LocalDate termin) {
        super(cislo, nazev, termin);
    }

    @Override
    public String getTyp() {
        return "Osobní úkol";
    }
}
