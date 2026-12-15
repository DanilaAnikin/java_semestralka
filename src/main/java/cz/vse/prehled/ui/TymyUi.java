package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.PracovniTym;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class TymyUi {

    private TymyUi() {
    }

    public static void spust(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            Ukladani ukladani
    ) {
        while (true) {
            out.println();
            out.println("Týmy:");
            List<PracovniTym> tymy = evidenceTymu.getVsichni();
            if (tymy.isEmpty()) {
                out.println("  Zatím nejsou evidovány žádné týmy.");
            } else {
                for (PracovniTym tym : tymy) {
                    out.println("  " + formatujRadekTymu(tym, evidenceClenu));
                }
            }
            out.println();
            out.println("1  Vytvořit nový tým");
            out.println("2  Upravit členy týmu");
            out.println("3  Odstranit tým");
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
                vytvorTym(scanner, out, evidenceClenu, evidenceTymu, ukladani);
            } else if (vstup.equals("2")) {
                upravClenyTymu(scanner, out, evidenceClenu, evidenceTymu, ukladani);
            } else if (vstup.equals("3")) {
                odstranTym(scanner, out, evidenceClenu, evidenceTymu, ukladani);
            } else {
                out.println("Zadej číslo 0–3.");
            }
        }
    }

    private static void vytvorTym(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            Ukladani ukladani
    ) {
        PracovniTym novyTym;
        while (true) {
            out.print("Cíl nového týmu > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String cil = scanner.nextLine();
            try {
                novyTym = evidenceTymu.vytvor(cil);
                ukladani.ulozAOznam(out, "Tým vytvořen: " + novyTym);
                break;
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
        if (evidenceClenu.getVsichni().isEmpty()) {
            out.println("Zatím nejsou evidováni žádní členové, můžeš je přidat později.");
            return;
        }
        if (ClenoveUi.potvrd(scanner, out, "Chceš do týmu rovnou přidat členy?")) {
            pridejClenyDoTymu(scanner, out, evidenceClenu, evidenceTymu, novyTym, ukladani);
        }
    }

    private static void upravClenyTymu(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            Ukladani ukladani
    ) {
        if (evidenceTymu.getVsichni().isEmpty()) {
            out.println("Neexistuje žádný tým.");
            return;
        }
        PracovniTym tym;
        while (true) {
            out.print("Kód týmu k úpravě (0 pro zpět) > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String vstup = scanner.nextLine().trim();
            if (vstup.equals("0")) {
                return;
            }
            try {
                tym = evidenceTymu.najdi(vstup);
                break;
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
        upravClenyKonkretnihoTymu(scanner, out, evidenceClenu, evidenceTymu, tym, ukladani);
    }

    private static void upravClenyKonkretnihoTymu(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            PracovniTym tym,
            Ukladani ukladani
    ) {
        while (true) {
            out.println();
            out.println("Tým " + formatujRadekTymu(tym, evidenceClenu));
            out.println();
            out.println("1  Přidat člena do týmu");
            out.println("2  Odebrat člena z týmu");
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
                pridejClenyDoTymu(scanner, out, evidenceClenu, evidenceTymu, tym, ukladani);
            } else if (vstup.equals("2")) {
                odeberClenaZTymu(scanner, out, evidenceTymu, tym, ukladani);
            } else {
                out.println("Zadej číslo 0–2.");
            }
        }
    }

    private static void pridejClenyDoTymu(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            PracovniTym tym,
            Ukladani ukladani
    ) {
        List<ClenTymu> vsichni = evidenceClenu.getVsichni();
        if (vsichni.isEmpty()) {
            out.println("Zatím nejsou evidováni žádní členové.");
            return;
        }
        out.println("Dostupní členové:");
        for (ClenTymu clen : vsichni) {
            out.println("  " + clen);
        }
        while (true) {
            out.print("Číslo člena k přidání (0 pro konec) > ");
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
            try {
                evidenceTymu.pridejClena(tym.getKod(), cislo, evidenceClenu);
                ClenTymu clen = evidenceClenu.najdi(cislo);
                ukladani.ulozAOznam(out, "Člen " + clen + " přidán do týmu " + tym.getKod() + ".");
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    private static void odeberClenaZTymu(
            Scanner scanner,
            PrintStream out,
            EvidenceTymu evidenceTymu,
            PracovniTym tym,
            Ukladani ukladani
    ) {
        if (tym.getCislaClenu().isEmpty()) {
            out.println("V týmu nejsou žádní členové.");
            return;
        }
        while (true) {
            out.print("Číslo člena k odebrání (0 pro zpět) > ");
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
            try {
                evidenceTymu.odeberClena(tym.getKod(), cislo);
                ukladani.ulozAOznam(out, "Člen #" + cislo + " odebrán z týmu " + tym.getKod() + ".");
                return;
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
    }

    private static void odstranTym(
            Scanner scanner,
            PrintStream out,
            EvidenceClenu evidenceClenu,
            EvidenceTymu evidenceTymu,
            Ukladani ukladani
    ) {
        if (evidenceTymu.getVsichni().isEmpty()) {
            out.println("Není co odstranit.");
            return;
        }
        while (true) {
            out.print("Kód týmu k odstranění (0 pro zpět) > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String vstup = scanner.nextLine().trim();
            if (vstup.equals("0")) {
                return;
            }
            PracovniTym tym;
            try {
                tym = evidenceTymu.najdi(vstup);
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
                continue;
            }
            if (!tym.getCislaClenu().isEmpty()) {
                out.println("Pozor: tým " + tym + " má členy: " + formatujClenyTymu(tym, evidenceClenu) + ".");
                if (!ClenoveUi.potvrd(scanner, out, "Opravdu chceš tým odstranit?")) {
                    out.println("Odstranění zrušeno.");
                    return;
                }
            }
            PracovniTym odstraneny = evidenceTymu.odstran(tym.getKod());
            ukladani.ulozAOznam(out, "Tým odstraněn: " + odstraneny);
            return;
        }
    }

    private static String formatujRadekTymu(PracovniTym tym, EvidenceClenu evidenceClenu) {
        if (tym.getCislaClenu().isEmpty()) {
            return tym + " (bez členů)";
        }
        return tym + " (členové: " + formatujClenyTymu(tym, evidenceClenu) + ")";
    }

    private static String formatujClenyTymu(PracovniTym tym, EvidenceClenu evidenceClenu) {
        return tym.getCislaClenu().stream()
                .map(cislo -> evidenceClenu.najdi(cislo).toString())
                .collect(Collectors.joining(", "));
    }
}
