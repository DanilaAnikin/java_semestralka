package cz.vse.prehled;

import cz.vse.prehled.logika.Terminy;

import java.io.Console;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.Scanner;

public class Main {

    private static final String VLASTNOST_DNES = "prehled.dnes";
    private static final String VYCHOZI_SOUBOR = "prehled.txt";

    public static void main(String[] args) {
        Clock hodiny;
        try {
            hodiny = vytvorHodiny(System.getProperty(VLASTNOST_DNES));
        } catch (IllegalArgumentException e) {
            System.err.println("Vlastnost -D" + VLASTNOST_DNES + ": " + e.getMessage());
            System.exit(1);
            return;
        }
        Path soubor = Path.of(args.length > 0 ? args[0] : VYCHOZI_SOUBOR);
        Scanner scanner = new Scanner(System.in, kodovaniKonzole());
        if (!new Aplikace(scanner, System.out, hodiny, soubor).spust()) {
            System.exit(1);
        }
    }

    static Clock vytvorHodiny(String datum) {
        if (datum == null || datum.isBlank()) {
            return Clock.systemDefaultZone();
        }
        ZoneId zona = ZoneId.systemDefault();
        return Clock.fixed(Terminy.parsuj(datum).atStartOfDay(zona).toInstant(), zona);
    }

    private static Charset kodovaniKonzole() {
        Console konzole = System.console();
        return konzole != null ? konzole.charset() : Charset.defaultCharset();
    }
}
