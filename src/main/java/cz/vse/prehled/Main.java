package cz.vse.prehled;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String dnes = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        System.out.println("==========================================");
        System.out.println("  Studijní a týmový přehled");
        System.out.println("  Dnes je " + dnes);
        System.out.println("==========================================");
        while (true) {
            System.out.println();
            System.out.println("1  Zobrazit přehled");
            System.out.println("2  Přidat termín");
            System.out.println("3  Členové týmu");
            System.out.println("4  Přidat příspěvek");
            System.out.println("5  Zobrazit detail");
            System.out.println("6  Označit jako hotové");
            System.out.println("0  Konec");
            System.out.print("Volba > ");
            if (!scanner.hasNextLine()) {
                return;
            }
            int volba;
            try {
                volba = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Zadej číslo 0–6.");
                continue;
            }
            if (volba == 0) {
                System.out.println("Na shledanou.");
                return;
            } else if (volba >= 1 && volba <= 6) {
                System.out.println("Tahle volba zatím není hotová.");
            } else {
                System.out.println("Volba musí být 0–6.");
            }
        }
    }
}
