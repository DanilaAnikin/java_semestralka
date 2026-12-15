package cz.vse.prehled.ui;

import cz.vse.prehled.logika.Terminy;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.IntFunction;

public final class Vstup {

    private Vstup() {
    }

    public static Optional<String> radek(Scanner scanner, PrintStream out, String vyzva) {
        out.print(vyzva + " > ");
        if (!scanner.hasNextLine()) {
            out.println();
            return Optional.empty();
        }
        return Optional.of(scanner.nextLine().trim());
    }

    public static Optional<Integer> cislo(Scanner scanner, PrintStream out, String vyzva) {
        while (true) {
            Optional<String> vstup = radek(scanner, out, vyzva);
            if (vstup.isEmpty()) {
                return Optional.empty();
            }
            int hodnota;
            try {
                hodnota = Integer.parseInt(vstup.get());
            } catch (NumberFormatException e) {
                out.println("Zadej platné číslo.");
                continue;
            }
            if (hodnota < 0) {
                out.println("Zadej kladné číslo nebo 0 pro zpět.");
                continue;
            }
            if (hodnota == 0) {
                return Optional.empty();
            }
            return Optional.of(hodnota);
        }
    }

    public static <T> Optional<T> vyber(
            Scanner scanner,
            PrintStream out,
            String vyzva,
            IntFunction<T> hledani
    ) {
        while (true) {
            Optional<Integer> cislo = cislo(scanner, out, vyzva);
            if (cislo.isEmpty()) {
                return Optional.empty();
            }
            try {
                return Optional.of(hledani.apply(cislo.get()));
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    public static Optional<String> text(
            Scanner scanner,
            PrintStream out,
            String vyzva,
            String chybaPrazdneho
    ) {
        while (true) {
            Optional<String> vstup = radek(scanner, out, vyzva);
            if (vstup.isEmpty()) {
                return Optional.empty();
            }
            if (!vstup.get().isEmpty()) {
                return vstup;
            }
            out.println(chybaPrazdneho);
        }
    }

    public static Optional<LocalDate> datum(Scanner scanner, PrintStream out, String vyzva) {
        while (true) {
            Optional<String> vstup = radek(scanner, out, vyzva);
            if (vstup.isEmpty()) {
                return Optional.empty();
            }
            try {
                return Optional.of(Terminy.parsuj(vstup.get()));
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }
}
