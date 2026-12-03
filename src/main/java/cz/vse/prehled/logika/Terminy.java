package cz.vse.prehled.logika;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class Terminy {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Terminy() {
    }

    public static LocalDate parsuj(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Datum je povinné.");
        }
        try {
            return LocalDate.parse(text.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Neplatné datum, zadej ho ve tvaru DD.MM.RRRR.");
        }
    }

    public static String formatuj(LocalDate datum) {
        return datum.format(FORMAT);
    }

    public static Skupina zarad(LocalDate termin, LocalDate dnes) {
        if (termin.isBefore(dnes)) {
            return Skupina.PO_TERMINU;
        }
        if (!termin.isAfter(dnes.plusDays(7))) {
            return Skupina.TENTO_TYDEN;
        }
        return Skupina.POZDEJI;
    }
}
