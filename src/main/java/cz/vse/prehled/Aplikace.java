package cz.vse.prehled;

import cz.vse.prehled.data.SouborPrehledu;
import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.ui.ClenoveUi;
import cz.vse.prehled.ui.Menu;
import cz.vse.prehled.ui.PolozkyUi;
import cz.vse.prehled.ui.PrehledUi;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Scanner;

public class Aplikace {

    private final Scanner scanner;
    private final PrintStream out;
    private final Clock hodiny;
    private final EvidenceClenu clenove = new EvidenceClenu();
    private final EvidenceTymu tymy = new EvidenceTymu();
    private final EvidencePolozek polozky = new EvidencePolozek();
    private final SouborPrehledu soubor;
    private final Ukladani ukladani;

    public Aplikace(Scanner scanner, PrintStream out, Clock hodiny, Path cesta) {
        if (scanner == null || out == null || hodiny == null || cesta == null) {
            throw new IllegalArgumentException("Aplikace potřebuje vstup, výstup, hodiny i cestu k souboru.");
        }
        this.scanner = scanner;
        this.out = out;
        this.hodiny = hodiny;
        this.soubor = new SouborPrehledu(cesta);
        this.ukladani = () -> soubor.uloz(clenove, tymy, polozky);
    }

    public boolean spust() {
        try {
            soubor.nacti(clenove, tymy, polozky);
        } catch (IOException e) {
            out.println("Data se nepodařilo načíst: " + e.getMessage());
            out.println("Oprav nebo přejmenuj soubor " + soubor.getSoubor() + " a spusť aplikaci znovu.");
            return false;
        }
        out.println(Menu.uvitani(dnes()));
        while (true) {
            out.println();
            out.println(Menu.nabidka());
            out.print("Volba > ");
            if (!scanner.hasNextLine()) {
                out.println();
                return true;
            }
            int volba;
            try {
                volba = Menu.parsujVolbu(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
                continue;
            }
            if (volba == Menu.KONEC) {
                out.println("Na shledanou.");
                return true;
            }
            proved(volba);
        }
    }

    private void proved(int volba) {
        switch (volba) {
            case 1 -> PrehledUi.zobrazPrehled(scanner, out, polozky, dnes());
            case 2 -> PolozkyUi.pridejTermin(scanner, out, polozky, clenove, ukladani);
            case 3 -> ClenoveUi.spust(scanner, out, clenove, tymy, polozky, ukladani);
            case 4 -> PrehledUi.pridejPrispevek(scanner, out, polozky, clenove, dnes(), ukladani);
            case 5 -> PrehledUi.zobrazDetail(scanner, out, polozky);
            case 6 -> PolozkyUi.oznacHotove(scanner, out, polozky, ukladani);
            default -> throw new IllegalArgumentException("Neznámá volba " + volba + ".");
        }
    }

    private LocalDate dnes() {
        return LocalDate.now(hodiny);
    }
}
