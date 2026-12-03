package cz.vse.prehled.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class Menu {

    public static final int KONEC = 0;
    private static final int NEJVYSSI_VOLBA = 6;
    private static final String CARA = "==========================================";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private Menu() {
    }

    public static String uvitani(LocalDate dnes) {
        return String.join(System.lineSeparator(),
                CARA,
                "  Studijní a týmový přehled",
                "  Dnes je " + dnes.format(FORMAT),
                CARA);
    }

    public static String nabidka() {
        return String.join(System.lineSeparator(),
                "1  Zobrazit přehled",
                "2  Přidat termín",
                "3  Členové týmu",
                "4  Přidat příspěvek",
                "5  Zobrazit detail",
                "6  Označit jako hotové",
                "0  Konec");
    }

    public static int parsujVolbu(String vstup) {
        if (vstup == null) {
            throw new IllegalArgumentException("Zadej číslo 0–6.");
        }
        int volba;
        try {
            volba = Integer.parseInt(vstup.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Zadej číslo 0–6.");
        }
        if (volba < KONEC || volba > NEJVYSSI_VOLBA) {
            throw new IllegalArgumentException("Volba musí být 0–6.");
        }
        return volba;
    }
}
