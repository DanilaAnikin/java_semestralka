package cz.vse.prehled.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Prispevek {

    private static final DateTimeFormatter FORMAT_DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final ClenTymu autor;
    private final LocalDate datum;
    private final String popis;

    public Prispevek(ClenTymu autor, LocalDate datum, String popis) {
        if (autor == null) {
            throw new IllegalArgumentException("Autor je povinný.");
        }
        if (datum == null) {
            throw new IllegalArgumentException("Datum je povinné.");
        }
        if (popis == null || popis.isBlank()) {
            throw new IllegalArgumentException("Popis je povinný.");
        }
        this.autor = autor;
        this.datum = datum;
        this.popis = popis;
    }

    public ClenTymu getAutor() {
        return autor;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public String getPopis() {
        return popis;
    }

    @Override
    public String toString() {
        return datum.format(FORMAT_DATA) + " | " + autor.getJmeno() + " | " + popis;
    }
}
