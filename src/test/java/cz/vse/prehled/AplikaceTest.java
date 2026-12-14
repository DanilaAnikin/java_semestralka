package cz.vse.prehled;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AplikaceTest {

    private static final String PREHLED = String.join("\n",
            "Otevřené položky",
            "Po termínu",
            "  #3 Osobní úkol | Domácí úloha | 06.12.2026",
            "Dnes a dalších 7 dní",
            "  #1 Zkouška | Programování v Javě | 10.12.2026",
            "  #2 Týmový úkol | Prezentace | 11.12.2026",
            "     Odpovídá Klára | Zatím bez příspěvku",
            "Později",
            "  #4 Zkouška | Matematika | 18.12.2026");

    private static final String VSTUP_SCENARE = String.join("\n", "1", "1", "4", "2", "1",
            "Připravila jsem osnovu prezentace.", "5", "2", "1", "2", "3", "0", "0") + "\n";

    @TempDir
    Path slozka;

    private Path soubor;
    private boolean vysledek;

    @BeforeEach
    void pripravSoubor() {
        soubor = slozka.resolve("prehled.txt");
    }

    private void zkopirujUkazku() throws IOException {
        Files.copy(Path.of("ukazka", "prehled.txt"), soubor);
    }

    private String spust(String vstup) {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        ZoneId zona = ZoneId.systemDefault();
        Clock hodiny = Clock.fixed(LocalDate.of(2026, 12, 7).atStartOfDay(zona).toInstant(), zona);
        Aplikace aplikace = new Aplikace(new Scanner(vstup), new PrintStream(vystup, true, StandardCharsets.UTF_8),
                hodiny, soubor);
        vysledek = aplikace.spust();
        return vystup.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static int najdiZa(String text, String hledany, int od) {
        int index = text.indexOf(hledany, od);
        assertTrue(index >= 0, "Ve výstupu za pozicí " + od + " chybí:\n" + hledany);
        return index + hledany.length();
    }

    @Test
    void kontrolniScenarPodleNavrhu() throws IOException {
        zkopirujUkazku();

        String text = spust(VSTUP_SCENARE);

        assertTrue(vysledek);
        int i = najdiZa(text, "Dnes je 07.12.2026", 0);
        i = najdiZa(text, PREHLED, i);
        i = najdiZa(text, "Příspěvek uložen.", i);
        i = najdiZa(text, "#2 Prezentace | Otevřená | Termín 11.12.2026\n"
                + "07.12.2026 | Klára | Připravila jsem osnovu prezentace.", i);
        i = najdiZa(text, "Historie hotových položek\n"
                + "  #5 Osobní úkol | Esej z ekonomie | 01.12.2026\n"
                + "  #6 Týmový úkol | Analýza požadavků | 04.12.2026\n"
                + "     03.12.2026 | Eva | Sepsala jsem požadavky; prošli jsme je spolu.", i);
        i = najdiZa(text, "  #1 Klára [A, B]\n  #2 Tomáš [A]\n  #3 Eva [B]", i);
        najdiZa(text, "Na shledanou.", i);
    }

    @Test
    void scenarZapiseNovyPrispevekPredPrispevkemUkolu6() throws IOException {
        zkopirujUkazku();

        spust(VSTUP_SCENARE);

        String obsah = Files.readString(soubor, StandardCharsets.UTF_8);
        assertTrue(obsah.contains("PRISPEVEK;2;1;07.12.2026;Připravila jsem osnovu prezentace.\n"
                + "PRISPEVEK;6;3;03.12.2026;Sepsala jsem požadavky\\; prošli jsme je spolu.\n"), obsah);
    }

    @Test
    void poNovemSpusteniPrehledUkazePosledniPrispevek() throws IOException {
        zkopirujUkazku();
        spust(VSTUP_SCENARE);

        String text = spust("1\n1\n0\n");

        assertTrue(vysledek);
        assertTrue(text.contains("  #2 Týmový úkol | Prezentace | 11.12.2026\n"
                + "     Odpovídá Klára | Poslední příspěvek 07.12.2026"), text);
    }

    @Test
    void poskozenySouborSeNeprepiseAAplikaceSkonci() throws IOException {
        Files.writeString(soubor, "PREHLED;1\nCLEN;x;Klára\n", StandardCharsets.UTF_8);

        String text = spust("2\n1\nMatematika\n18.12.2026\n0\n");

        assertFalse(vysledek);
        assertTrue(text.contains("Data se nepodařilo načíst: prehled.txt, řádek 2: "), text);
        assertTrue(text.contains("Oprav nebo přejmenuj soubor " + soubor + " a spusť aplikaci znovu."), text);
        assertFalse(text.contains("Volba > "), text);
        assertEquals("PREHLED;1\nCLEN;x;Klára\n", Files.readString(soubor, StandardCharsets.UTF_8));
    }

    @Test
    void konecVstupuVMenuAplikaciUkonci() throws IOException {
        zkopirujUkazku();

        String text = spust("");

        assertTrue(vysledek);
        assertTrue(text.contains("Volba > "), text);
        assertFalse(text.contains("Na shledanou."), text);
    }

    @Test
    void prvniSpusteniBezSouboruZacneSPrazdnymPrehledemAPrvniZmenuUlozi() throws IOException {
        String text = spust("1\n1\n2\n1\nMatematika\n18.12.2026\n0\n");

        assertTrue(vysledek);
        assertTrue(text.contains("Otevřené položky\nŽádné otevřené položky."), text);
        assertTrue(text.contains("Termín uložen: #1 Zkouška | Matematika | 18.12.2026"), text);
        assertTrue(Files.readString(soubor, StandardCharsets.UTF_8)
                .contains("POLOZKA;ZKOUSKA;1;Matematika;18.12.2026;OTEVRENA\n"));
    }

    @Test
    void neplatnaVolbaVMenuSeOpakuje() throws IOException {
        zkopirujUkazku();

        String text = spust("9\nahoj\n0\n");

        assertTrue(text.contains("Volba musí být 0–6."), text);
        assertTrue(text.contains("Zadej číslo 0–6."), text);
        assertTrue(text.contains("Na shledanou."), text);
    }

    @Test
    void neuspesneUlozeniOznamiChybu() throws IOException {
        Path souborMistoSlozky = slozka.resolve("soubor-misto-slozky");
        Files.writeString(souborMistoSlozky, "", StandardCharsets.UTF_8);
        soubor = souborMistoSlozky.resolve("prehled.txt");

        String text = spust("2\n1\nMatematika\n18.12.2026\n0\n");

        assertTrue(text.contains("Změnu se nepodařilo uložit: "), text);
        assertFalse(text.contains("Termín uložen"), text);
    }

    @Test
    void chybejiciParametrJeChyba() {
        Clock hodiny = Clock.systemDefaultZone();
        PrintStream out = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> new Aplikace(null, out, hodiny, soubor));
        assertThrows(IllegalArgumentException.class, () -> new Aplikace(new Scanner(""), null, hodiny, soubor));
        assertThrows(IllegalArgumentException.class, () -> new Aplikace(new Scanner(""), out, null, soubor));
        assertThrows(IllegalArgumentException.class, () -> new Aplikace(new Scanner(""), out, hodiny, null));
    }
}
