package cz.vse.prehled.data;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ZaznamTxtTest {

    @Test
    void obycejnyZaznamSeSpojiStrednikem() {
        assertEquals("CLEN;1;Klára", ZaznamTxt.sloz(List.of("CLEN", "1", "Klára")));
    }

    @Test
    void obycejnyRadekSeRozlozi() {
        assertEquals(List.of("CLEN", "1", "Klára"), ZaznamTxt.rozloz("CLEN;1;Klára"));
    }

    @Test
    void prazdnaPoleSeZachovajiIPosledni() {
        assertEquals(List.of("a", "", "b"), ZaznamTxt.rozloz("a;;b"));
        assertEquals(List.of("a", ""), ZaznamTxt.rozloz("a;"));
        assertEquals(List.of(""), ZaznamTxt.rozloz(""));
        assertEquals(List.of("", "", ""), ZaznamTxt.rozloz(";;"));
    }

    @Test
    void prazdnePosledniPoleSeZapiseZaStrednik() {
        assertEquals("TYM;B;Bez členů;", ZaznamTxt.sloz(List.of("TYM", "B", "Bez členů", "")));
    }

    @Test
    void strednikAZpetneLomitkoSeVHodnoteEscapuji() {
        assertEquals("Osnova\\; úvod;C:\\\\data", ZaznamTxt.sloz(List.of("Osnova; úvod", "C:\\data")));
    }

    @Test
    void escapovanyStrednikAZpetneLomitkoSeNactou() {
        assertEquals(List.of("Osnova; úvod", "C:\\data"), ZaznamTxt.rozloz("Osnova\\; úvod;C:\\\\data"));
    }

    @Test
    void zapisAZpetneCteniVratiStejnaPole() {
        List<List<String>> zaznamy = List.of(
                List.of(""),
                List.of("", ""),
                List.of("a", "", ""),
                List.of(";", "\\", "\\;", ";;", "konec\\"),
                List.of("PRISPEVEK", "2", "1", "07.12.2026", "Připravila jsem osnovu; zbývá úvod."));
        for (List<String> pole : zaznamy) {
            assertEquals(pole, ZaznamTxt.rozloz(ZaznamTxt.sloz(pole)));
        }
    }

    @Test
    void zpetneLomitkoNaKonciRadkuJeChyba() {
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> ZaznamTxt.rozloz("CLEN;1;Klára\\"));
        assertEquals("Řádek končí zpětným lomítkem.", chyba.getMessage());
    }

    @Test
    void neplatnaEscapeSekvenceJeChyba() {
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> ZaznamTxt.rozloz("CLEN;1;Klá\\ra"));
        assertEquals("Neplatná escape sekvence \\r.", chyba.getMessage());
    }

    @Test
    void konecRadkuVHodnoteJeChyba() {
        assertThrows(IllegalArgumentException.class, () -> ZaznamTxt.sloz(List.of("první\ndruhý")));
        assertThrows(IllegalArgumentException.class, () -> ZaznamTxt.sloz(List.of("první\rdruhý")));
    }

    @Test
    void chybejiciHodnotaJeChyba() {
        assertThrows(IllegalArgumentException.class, () -> ZaznamTxt.sloz(Arrays.asList("CLEN", null)));
    }

    @Test
    void prazdnyZaznamJeChyba() {
        assertThrows(IllegalArgumentException.class, () -> ZaznamTxt.sloz(List.of()));
        assertThrows(IllegalArgumentException.class, () -> ZaznamTxt.sloz(null));
        assertThrows(IllegalArgumentException.class, () -> ZaznamTxt.rozloz(null));
    }
}
