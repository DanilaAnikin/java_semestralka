package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.Prispevek;
import cz.vse.prehled.model.TymovyUkol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrehledUiTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);
    private final ByteArrayOutputStream vystup = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(vystup, true, StandardCharsets.UTF_8);
    private final AtomicInteger pocetUlozeni = new AtomicInteger();
    private final Ukladani ukladani = () -> pocetUlozeni.incrementAndGet();

    private EvidenceClenu clenove;
    private EvidencePolozek polozky;
    private ClenTymu klara;

    @BeforeEach
    void pripravDataZUkazkyPdf() {
        clenove = new EvidenceClenu();
        klara = clenove.pridej("Klára");
        clenove.pridej("Tomáš");
        ClenTymu eva = clenove.pridej("Eva");

        polozky = new EvidencePolozek();
        polozky.pridejZkousku("Programování v Javě", LocalDate.of(2026, 12, 10));
        polozky.pridejTymovyUkol("Prezentace", LocalDate.of(2026, 12, 11), klara);
        polozky.pridejOsobniUkol("Domácí úloha", LocalDate.of(2026, 12, 6));
        polozky.pridejZkousku("Matematika", LocalDate.of(2026, 12, 18));
        polozky.pridejOsobniUkol("Esej z ekonomie", LocalDate.of(2026, 12, 1));
        polozky.pridejTymovyUkol("Analýza požadavků", LocalDate.of(2026, 12, 4), eva);
        polozky.pridejPrispevek(6, eva, LocalDate.of(2026, 12, 3), "Sepsala jsem požadavky; prošli jsme je spolu.");
        polozky.oznacHotovou(5);
        polozky.oznacHotovou(6);
    }

    @Test
    void prehledOtevrenychPolozekZUkazkyPdf() {
        PrehledUi.zobrazPrehled(vstup("1"), out, polozky, dnes);

        assertTrue(text().contains("""
                Otevřené položky
                Po termínu
                  #3 Osobní úkol | Domácí úloha | 06.12.2026
                Dnes a dalších 7 dní
                  #1 Zkouška | Programování v Javě | 10.12.2026
                  #2 Týmový úkol | Prezentace | 11.12.2026
                     Odpovídá Klára | Zatím bez příspěvku
                Později
                  #4 Zkouška | Matematika | 18.12.2026
                """));
    }

    @Test
    void historieObsahujePrispevkyHotovehoTymovehoUkolu() {
        PrehledUi.zobrazPrehled(vstup("2"), out, polozky, dnes);

        assertTrue(text().contains("""
                Historie hotových položek
                  #5 Osobní úkol | Esej z ekonomie | 01.12.2026
                  #6 Týmový úkol | Analýza požadavků | 04.12.2026
                     03.12.2026 | Eva | Sepsala jsem požadavky; prošli jsme je spolu.
                """));
    }

    @Test
    void neplatnaVolbaVypiseChybuAZnovuJenVyzvu() {
        PrehledUi.zobrazPrehled(vstup("9", "1"), out, polozky, dnes);

        String text = text();
        assertTrue(text.contains("Zadej číslo 0–2.\nVolba > Otevřené položky\n"));
        assertEquals(text.indexOf("2  Historie hotových"), text.lastIndexOf("2  Historie hotových"));
    }

    @Test
    void poJednomVypisuMetodaSkonciAZbytekVstupuZustane() {
        Scanner scanner = vstup("1", "5");

        PrehledUi.zobrazPrehled(scanner, out, polozky, dnes);

        assertTrue(scanner.hasNextLine());
        assertEquals("5", scanner.nextLine());
    }

    @Test
    void nulaIKonecVstupuVPrehleduNicNevypisi() {
        PrehledUi.zobrazPrehled(vstup("0"), out, polozky, dnes);
        PrehledUi.zobrazPrehled(new Scanner(""), out, polozky, dnes);

        assertFalse(text().contains("Po termínu"));
        assertFalse(text().contains("Historie hotových položek"));
    }

    @Test
    void celyPrubehPrispevkuZUkazkyPdfSOpravami() {
        PrehledUi.pridejPrispevek(
                vstup("99", "1", "6", "2", "9", "1", "", "Připravila jsem osnovu prezentace."),
                out, polozky, clenove, dnes, ukladani);

        String text = text();
        assertTrue(text.contains("Otevřené týmové úkoly:\n  #2 Týmový úkol | Prezentace | 11.12.2026\n"));
        assertTrue(text.contains("Položka s tímto číslem neexistuje."));
        assertTrue(text.contains("Položka #1 není týmový úkol."));
        assertTrue(text.contains("Úkol #6 je už hotový."));
        assertTrue(text.contains("Členové:\n  #1 Klára\n  #2 Tomáš\n  #3 Eva\n"));
        assertTrue(text.contains("Člen s tímto číslem neexistuje."));
        assertTrue(text.contains("Popis je povinný."));
        assertTrue(text.contains("Příspěvek uložen."));
        assertEquals(1, pocetUlozeni.get());

        TymovyUkol ukol = polozky.najdiOtevrenyTymovyUkol(2);
        List<Prispevek> prispevky = ukol.getPrispevky();
        assertEquals(1, prispevky.size());
        assertSame(klara, prispevky.get(0).getAutor());
        assertEquals(dnes, prispevky.get(0).getDatum());
        assertEquals("Připravila jsem osnovu prezentace.", prispevky.get(0).getPopis());
        assertFalse(ukol.isHotova());
    }

    @Test
    void nulaVCisleUkoluNicNezmeni() {
        PrehledUi.pridejPrispevek(vstup("0"), out, polozky, clenove, dnes, ukladani);

        assertTrue(polozky.najdiOtevrenyTymovyUkol(2).getPrispevky().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void nulaVCisleClenaNicNezmeni() {
        PrehledUi.pridejPrispevek(vstup("2", "0"), out, polozky, clenove, dnes, ukladani);

        assertTrue(polozky.najdiOtevrenyTymovyUkol(2).getPrispevky().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void konecVstupuPredPopisemNicNezmeni() {
        PrehledUi.pridejPrispevek(vstup("2", "1"), out, polozky, clenove, dnes, ukladani);

        assertTrue(polozky.najdiOtevrenyTymovyUkol(2).getPrispevky().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void bezOtevrenehoTymovehoUkoluVypiseZpravu() {
        PrehledUi.pridejPrispevek(vstup("1"), out, new EvidencePolozek(), clenove, dnes, ukladani);

        assertTrue(text().contains("Žádný otevřený týmový úkol."));
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void detailPoOpraveChybnehoCisla() {
        PrehledUi.zobrazDetail(vstup("99", "2"), out, polozky);

        String text = text();
        assertTrue(text.contains("Položka s tímto číslem neexistuje."));
        assertTrue(text.contains("#2 Prezentace | Otevřená | Termín 11.12.2026\nZatím bez příspěvku\n"));
    }

    @Test
    void detailBezPolozekVypiseZpravu() {
        PrehledUi.zobrazDetail(vstup("1"), out, new EvidencePolozek());

        assertTrue(text().contains("Zatím nejsou žádné položky."));
    }

    private Scanner vstup(String... radky) {
        return new Scanner(String.join(System.lineSeparator(), radky) + System.lineSeparator());
    }

    private String text() {
        return vystup.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
