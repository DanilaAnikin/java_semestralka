package cz.vse.prehled;

import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.ui.ClenoveUi;
import cz.vse.prehled.ui.Menu;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        EvidenceClenu evidenceClenu = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        System.out.println(Menu.uvitani(LocalDate.now()));
        while (true) {
            System.out.println();
            System.out.println(Menu.nabidka());
            System.out.print("Volba > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            int volba;
            try {
                volba = Menu.parsujVolbu(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            }
            if (volba == Menu.KONEC) {
                System.out.println("Na shledanou.");
                return;
            }
            if (volba == 3) {
                ClenoveUi.spust(scanner, System.out, evidenceClenu, evidenceTymu, new EvidencePolozek(), () -> { });
            } else {
                System.out.println("Tahle volba zatím není hotová.");
            }
        }
    }
}
