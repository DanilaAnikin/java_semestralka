package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PolozkyUiTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);
    private final ByteArrayOutputStream vystup = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(vystup, true, StandardCharsets.UTF_8);
    private final AtomicInteger pocetUlozeni = new AtomicInteger();
    private final Ukladani ukladani = () -> pocetUlozeni.incrementAndGet();

    private EvidencePolozek polozky;
    private EvidenceClenu clenove;
    private ClenTymu klara;

    @BeforeEach
    void pripravEvidence() {
        polozky = new EvidencePolozek();
        clenove = new EvidenceClenu();
        klara = clenove.pridej("Klára");
        clenove.pridej("Tomáš");
    }

    @Test
    void pridaZkouskuPoOpraveNeplatnehoTypuNazvuAData() {
        PolozkyUi.pridejTermin(
                vstup("9", "abc", "1", "   ", "Programování v Javě", "31.02.2026", "spatne", "10.12.2026"),
                out, polozky, clenove, ukladani);

        String text = text();
        assertTrue(text.contains("Typ položky:\n1  Zkouška\n2  Osobní úkol\n3  Týmový úkol\n0  Zpět\n"));
        assertTrue(text.contains("Zadej číslo 0–3.\nVolba > "));
        assertEquals(text.indexOf("Typ položky:"), text.lastIndexOf("Typ položky:"));
        assertTrue(text.contains("Název je povinný."));
        assertTrue(text.contains("Neplatné datum, zadej ho ve tvaru DD.MM.RRRR."));
        assertTrue(text.contains("Termín uložen: #1 Zkouška | Programování v Javě | 10.12.2026"));
        assertEquals(1, pocetUlozeni.get());

        StudijniPolozka polozka = polozky.najdi(1);
        assertInstanceOf(Zkouska.class, polozka);
        assertEquals("Programování v Javě", polozka.getNazev());
        assertEquals(dnes.plusDays(3), polozka.getTermin());
    }

    @Test
    void pridaOsobniUkol() {
        PolozkyUi.pridejTermin(
                vstup("2", "Domácí úloha", "07.12.2026"),
                out, polozky, clenove, ukladani);

        assertTrue(text().contains("Termín uložen: #1 Osobní úkol | Domácí úloha | 07.12.2026"));
        assertEquals(1, pocetUlozeni.get());

        StudijniPolozka polozka = polozky.najdi(1);
        assertInstanceOf(OsobniUkol.class, polozka);
        assertEquals(dnes, polozka.getTermin());
    }

    @Test
    void pridaTymovyUkolPoOpraveNeexistujicihoClena() {
        PolozkyUi.pridejTermin(
                vstup("3", "Prezentace", "11.12.2026", "99", "abc", "1"),
                out, polozky, clenove, ukladani);

        String text = text();
        assertTrue(text.contains("Členové:\n  #1 Klára\n  #2 Tomáš\n"));
        assertTrue(text.contains("Člen s tímto číslem neexistuje."));
        assertTrue(text.contains("Zadej platné číslo."));
        assertTrue(text.contains("Termín uložen: #1 Týmový úkol | Prezentace | 11.12.2026"));
        assertEquals(1, pocetUlozeni.get());

        TymovyUkol ukol = assertInstanceOf(TymovyUkol.class, polozky.najdi(1));
        assertSame(klara, ukol.getOdpovedny());
        assertEquals(dnes.plusDays(4), ukol.getTermin());
    }

    @Test
    void tymovyUkolBezClenuVypiseUpozorneniANicNeulozi() {
        PolozkyUi.pridejTermin(
                vstup("3"),
                out, polozky, new EvidenceClenu(), ukladani);

        assertTrue(text().contains("Nejdřív přidej člena týmu (volba 3)."));
        assertTrue(polozky.getVsechny().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void nulaVeVolbeTypuAVVyberuClenaNicNeprida() {
        PolozkyUi.pridejTermin(vstup("0"), out, polozky, clenove, ukladani);
        PolozkyUi.pridejTermin(vstup("3", "Prezentace", "11.12.2026", "0"), out, polozky, clenove, ukladani);

        assertTrue(polozky.getVsechny().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void konecVstupuUprostredPridaniNicNeprida() {
        PolozkyUi.pridejTermin(vstup("1", "Zkouška"), out, polozky, clenove, ukladani);

        assertTrue(polozky.getVsechny().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void oznacHotoveOpraviNeexistujiciAUzHotovouPolozkuAUlozi() {
        polozky.pridejZkousku("Hotová zkouška", dnes.minusDays(1));
        polozky.oznacHotovou(1);
        polozky.pridejOsobniUkol("Domácí úloha", dnes.plusDays(2));

        PolozkyUi.oznacHotove(vstup("abc", "99", "1", "2"), out, polozky, ukladani);

        String text = text();
        assertTrue(text.contains("Zadej platné číslo."));
        assertTrue(text.contains("Položka s tímto číslem neexistuje."));
        assertTrue(text.contains("Položka už je hotová."));
        assertTrue(text.contains("Položka #2 přesunuta do historie hotových."));
        assertTrue(polozky.najdi(2).isHotova());
        assertEquals(1, pocetUlozeni.get());
    }

    @Test
    void oznacHotoveBezOtevrenychPolozekVypiseZpravu() {
        PolozkyUi.oznacHotove(vstup("1"), out, polozky, ukladani);

        polozky.pridejZkousku("Hotová zkouška", dnes);
        polozky.oznacHotovou(1);
        PolozkyUi.oznacHotove(vstup("1"), out, polozky, ukladani);

        String text = text();
        assertEquals(2, text.split("Žádná otevřená položka\\.", -1).length - 1);
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void oznacHotoveSNulouNeboKoncemVstupuNicNezmeni() {
        polozky.pridejZkousku("Programování v Javě", dnes.plusDays(3));

        PolozkyUi.oznacHotove(vstup("0"), out, polozky, ukladani);
        PolozkyUi.oznacHotove(new Scanner(""), out, polozky, ukladani);

        assertFalse(polozky.najdi(1).isHotova());
        assertEquals(0, pocetUlozeni.get());
    }

    private Scanner vstup(String... radky) {
        return new Scanner(String.join(System.lineSeparator(), radky) + System.lineSeparator());
    }

    private String text() {
        return vystup.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
