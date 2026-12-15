package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.PrehledTerminu;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.TymovyUkol;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public final class PrehledUi {

    private PrehledUi() {
    }

    public static void zobrazPrehled(Scanner scanner, PrintStream out, EvidencePolozek polozky, LocalDate dnes) {
        out.println("1  Otevřené položky");
        out.println("2  Historie hotových");
        out.println("0  Zpět");
        while (true) {
            Optional<String> volba = Vstup.radek(scanner, out, "Volba");
            if (volba.isEmpty() || volba.get().equals("0")) {
                return;
            }
            if (volba.get().equals("1")) {
                out.println("Otevřené položky");
                vypis(out, PrehledTerminu.otevrenePolozky(polozky.getOtevrene(), dnes));
                return;
            }
            if (volba.get().equals("2")) {
                out.println("Historie hotových položek");
                vypis(out, PrehledTerminu.historie(polozky.getHotove()));
                return;
            }
            out.println("Zadej číslo 0–2.");
        }
    }

    public static void pridejPrispevek(
            Scanner scanner,
            PrintStream out,
            EvidencePolozek polozky,
            EvidenceClenu clenove,
            LocalDate dnes,
            Ukladani ukladani
    ) {
        List<TymovyUkol> ukoly = polozky.getOtevreneTymoveUkoly();
        if (ukoly.isEmpty()) {
            out.println("Žádný otevřený týmový úkol.");
            return;
        }
        out.println("Otevřené týmové úkoly:");
        ukoly.forEach(ukol -> out.println("  " + ukol));
        Optional<TymovyUkol> ukol =
                Vstup.vyber(scanner, out, "Číslo úkolu (0 pro zpět)", polozky::najdiOtevrenyTymovyUkol);
        if (ukol.isEmpty()) {
            return;
        }
        out.println("Členové:");
        clenove.getVsichni().forEach(clen -> out.println("  " + clen));
        Optional<ClenTymu> autor = Vstup.vyber(scanner, out, "Číslo člena (0 pro zpět)", clenove::najdi);
        if (autor.isEmpty()) {
            return;
        }
        Optional<String> popis = Vstup.text(scanner, out, "Popis", "Popis je povinný.");
        if (popis.isEmpty()) {
            return;
        }
        polozky.pridejPrispevek(ukol.get().getCislo(), autor.get(), dnes, popis.get());
        ukladani.ulozAOznam(out, "Příspěvek uložen.");
    }

    public static void zobrazDetail(Scanner scanner, PrintStream out, EvidencePolozek polozky) {
        if (polozky.getVsechny().isEmpty()) {
            out.println("Zatím nejsou žádné položky.");
            return;
        }
        Vstup.vyber(scanner, out, "Číslo položky (0 pro zpět)", polozky::najdi)
                .ifPresent(polozka -> vypis(out, PrehledTerminu.detail(polozka)));
    }

    private static void vypis(PrintStream out, List<String> radky) {
        radky.forEach(out::println);
    }
}
