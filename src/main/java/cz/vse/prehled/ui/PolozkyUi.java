package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.StudijniPolozka;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Scanner;

public final class PolozkyUi {

    private PolozkyUi() {
    }

    public static void pridejTermin(
            Scanner scanner,
            PrintStream out,
            EvidencePolozek polozky,
            EvidenceClenu clenove,
            Ukladani ukladani
    ) {
        out.println("Typ položky:");
        out.println("1  Zkouška");
        out.println("2  Osobní úkol");
        out.println("3  Týmový úkol");
        out.println("0  Zpět");
        String typ;
        while (true) {
            Optional<String> volba = Vstup.radek(scanner, out, "Volba");
            if (volba.isEmpty() || volba.get().equals("0")) {
                return;
            }
            if (volba.get().equals("1") || volba.get().equals("2") || volba.get().equals("3")) {
                typ = volba.get();
                break;
            }
            out.println("Zadej číslo 0–3.");
        }
        if (typ.equals("3") && clenove.getVsichni().isEmpty()) {
            out.println("Nejdřív přidej člena týmu (volba 3).");
            return;
        }
        Optional<String> nazev = Vstup.text(scanner, out, "Název", "Název je povinný.");
        if (nazev.isEmpty()) {
            return;
        }
        Optional<LocalDate> termin = Vstup.datum(scanner, out, "Termín (DD.MM.RRRR)");
        if (termin.isEmpty()) {
            return;
        }
        StudijniPolozka polozka;
        switch (typ) {
            case "1" -> polozka = polozky.pridejZkousku(nazev.get(), termin.get());
            case "2" -> polozka = polozky.pridejOsobniUkol(nazev.get(), termin.get());
            default -> {
                out.println("Členové:");
                clenove.getVsichni().forEach(clen -> out.println("  " + clen));
                Optional<ClenTymu> odpovedny = Vstup.vyber(
                        scanner, out, "Číslo odpovědného člena (0 pro zpět)", clenove::najdi);
                if (odpovedny.isEmpty()) {
                    return;
                }
                polozka = polozky.pridejTymovyUkol(nazev.get(), termin.get(), odpovedny.get());
            }
        }
        ukladani.ulozAOznam(out, "Termín uložen: " + polozka);
    }

    public static void oznacHotove(
            Scanner scanner,
            PrintStream out,
            EvidencePolozek polozky,
            Ukladani ukladani
    ) {
        if (polozky.getOtevrene().isEmpty()) {
            out.println("Žádná otevřená položka.");
            return;
        }
        Optional<StudijniPolozka> polozka = Vstup.vyber(
                scanner, out, "Číslo položky (0 pro zpět)", polozky::oznacHotovou);
        if (polozka.isEmpty()) {
            return;
        }
        ukladani.ulozAOznam(out, "Položka #" + polozka.get().getCislo() + " přesunuta do historie hotových.");
    }
}
