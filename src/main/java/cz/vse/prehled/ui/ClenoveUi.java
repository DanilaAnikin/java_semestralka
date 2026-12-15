package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.PracovniTym;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class ClenoveUi {

    private ClenoveUi() {
    }

    public static void spust(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            EvidencePolozek evidencePolozek,
            Ukladani ukladani
    ) {
        while (true) {
            out.println();
            out.println("Členové týmu:");
            List<ClenTymu> clenove = evidenceClenu.getVsichni();
            if (clenove.isEmpty()) {
                out.println("  Zatím nejsou evidováni žádní členové.");
            } else {
                for (ClenTymu clen : clenove) {
                    out.println("  " + formatujRadekClena(clen, evidenceTymu));
                }
            }
            out.println();
            out.println("1  Přidat nového člena");
            out.println("2  Odstranit člena");
            out.println("3  Týmy");
            out.println("0  Zpět");
            out.print("Volba > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String vstup = scanner.nextLine().trim();
            if (vstup.equals("0")) {
                return;
            }
            if (vstup.equals("1")) {
                pridejClena(scanner, out, evidenceClenu, ukladani);
            } else if (vstup.equals("2")) {
                odstranClena(scanner, out, evidenceClenu, evidenceTymu, evidencePolozek, ukladani);
            } else if (vstup.equals("3")) {
                TymyUi.spust(scanner, out, evidenceClenu, evidenceTymu, ukladani);
            } else {
                out.println("Zadej číslo 0–3.");
            }
        }
    }

    static boolean potvrd(Scanner scanner, PrintStream out, String otazka) {
        while (true) {
            out.print(otazka + " (Y/N) > ");
            if (!scanner.hasNextLine()) {
                return false;
            }
            String odpoved = scanner.nextLine().trim().toUpperCase();
            if (odpoved.equals("Y")) {
                return true;
            }
            if (odpoved.equals("N")) {
                return false;
            }
            out.println("Zadej Y nebo N.");
        }
    }

    private static String formatujRadekClena(ClenTymu clen, EvidenceTymu evidenceTymu) {
        List<PracovniTym> tymy = evidenceTymu.tymyClena(clen.getCislo());
        if (tymy.isEmpty()) {
            return clen.toString();
        }
        String kody = tymy.stream()
                .map(PracovniTym::getKod)
                .collect(Collectors.joining(", "));
        return clen + " [" + kody + "]";
    }

    private static void pridejClena(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            Ukladani ukladani
    ) {
        while (true) {
            out.print("Jméno nového člena > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String jmeno = scanner.nextLine();
            try {
                ClenTymu novy = evidenceClenu.pridej(jmeno);
                ukladani.ulozAOznam(out, "Člen přidán: " + novy);
                return;
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    private static void odstranClena(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            EvidencePolozek evidencePolozek,
            Ukladani ukladani
    ) {
        if (evidenceClenu.getVsichni().isEmpty()) {
            out.println("Není koho odstranit.");
            return;
        }
        while (true) {
            out.print("Číslo člena k odstranění (0 pro zpět) > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String vstup = scanner.nextLine().trim();
            int cislo;
            try {
                cislo = Integer.parseInt(vstup);
            } catch (NumberFormatException e) {
                out.println("Zadej platné číslo člena.");
                continue;
            }
            if (cislo == 0) {
                return;
            }
            ClenTymu clen;
            try {
                clen = evidenceClenu.najdi(cislo);
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
                continue;
            }
            if (evidencePolozek.jeClenVyuzity(cislo)) {
                out.println("Člena nelze odstranit, je odpovědný za týmový úkol nebo má příspěvky.");
                return;
            }
            List<PracovniTym> aktivniTymy = evidenceTymu.tymyClena(cislo);
            if (!aktivniTymy.isEmpty()) {
                String kody = aktivniTymy.stream()
                        .map(PracovniTym::getKod)
                        .collect(Collectors.joining(", "));
                String popisTymu = aktivniTymy.size() == 1 ? "aktivního týmu" : "aktivních týmů";
                out.println("Pozor: " + clen + " je členem " + popisTymu + ": " + kody + ".");
                if (!potvrd(scanner, out, "Opravdu chceš člena odstranit?")) {
                    out.println("Odstranění zrušeno.");
                    return;
                }
                evidenceTymu.odeberClenaZeVsechTymu(cislo);
            }
            ClenTymu odstraneny = evidenceClenu.odstran(cislo);
            ukladani.ulozAOznam(out, "Člen odstraněn: " + odstraneny);
            return;
        }
    }
}
