package cz.vse.prehled.model;

import java.time.LocalDate;

public class Zkouska extends StudijniPolozka {

    public Zkouska(int cislo, String nazev, LocalDate termin) {
        super(cislo, nazev, termin);
    }

    @Override
    public String getTyp() {
        return "Zkouška";
    }
}
