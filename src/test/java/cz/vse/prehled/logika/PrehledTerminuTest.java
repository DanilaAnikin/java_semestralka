package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.Prispevek;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrehledTerminuTest {
    private final LocalDate dnes = LocalDate.of(2026, 12, 7);

    @Test
    void hraniceSkupinVceraDnesSedmyAOsmyDen() {
        Zkouska vcera = new Zkouska(1, "Včera", dnes.minusDays(1));
        Zkouska dnesni = new Zkouska(2, "Dnes", dnes);
        Zkouska sedmyDen = new Zkouska(3, "Sedmý den", dnes.plusDays(7));
        Zkouska osmyDen = new Zkouska(4, "Osmý den", dnes.plusDays(8));

        Map<Skupina, List<StudijniPolozka>> skupiny =
                PrehledTerminu.rozdelDoSkupin(List.of(osmyDen, sedmyDen, dnesni, vcera), dnes);

        assertEquals(List.of(vcera), skupiny.get(Skupina.PO_TERMINU));
        assertEquals(List.of(dnesni, sedmyDen), skupiny.get(Skupina.TENTO_TYDEN));
        assertEquals(List.of(osmyDen), skupiny.get(Skupina.POZDEJI));
    }

    @Test
    void hotovaPolozkaSeDoSkupinNedostane() {
        OsobniUkol hotovy = new OsobniUkol(1, "Hotový", dnes.plusDays(1));
        hotovy.oznacJakoHotovou();
        OsobniUkol otevreny = new OsobniUkol(2, "Otevřený", dnes.plusDays(1));

        Map<Skupina, List<StudijniPolozka>> skupiny =
                PrehledTerminu.rozdelDoSkupin(List.of(hotovy, otevreny), dnes);

        assertEquals(Map.of(Skupina.TENTO_TYDEN, List.of(otevreny)), skupiny);
    }

    @Test
    void veSkupineSeRadiPodleTerminuAPriShodePodleCisla() {
        Zkouska pozdejsi = new Zkouska(1, "Pozdější", dnes.plusDays(4));
        Zkouska dalsiStejnyDen = new Zkouska(3, "Další", dnes.plusDays(3));
        Zkouska prvniStejnyDen = new Zkouska(2, "První", dnes.plusDays(3));

        Map<Skupina, List<StudijniPolozka>> skupiny =
                PrehledTerminu.rozdelDoSkupin(List.of(pozdejsi, dalsiStejnyDen, prvniStejnyDen), dnes);

        assertEquals(List.of(prvniStejnyDen, dalsiStejnyDen, pozdejsi), skupiny.get(Skupina.TENTO_TYDEN));
    }

    @Test
    void prazdneSkupinyChybiAOstatniJdouVPoradiVyctu() {
        Zkouska pozdeji = new Zkouska(1, "Později", dnes.plusDays(20));
        Zkouska poTerminu = new Zkouska(2, "Po termínu", dnes.minusDays(5));

        Map<Skupina, List<StudijniPolozka>> skupiny =
                PrehledTerminu.rozdelDoSkupin(List.of(pozdeji, poTerminu), dnes);

        assertEquals(List.of(Skupina.PO_TERMINU, Skupina.POZDEJI), List.copyOf(skupiny.keySet()));
    }

    @Test
    void prehledOtevrenychPolozekZUkazkyPdf() {
        ClenTymu klara = new ClenTymu(1, "Klára");
        Zkouska java = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));
        TymovyUkol prezentace = new TymovyUkol(2, "Prezentace", LocalDate.of(2026, 12, 11), klara);
        OsobniUkol domaciUloha = new OsobniUkol(3, "Domácí úloha", LocalDate.of(2026, 12, 6));
        Zkouska matematika = new Zkouska(4, "Matematika", LocalDate.of(2026, 12, 18));
        OsobniUkol esej = new OsobniUkol(5, "Esej z ekonomie", LocalDate.of(2026, 12, 1));
        esej.oznacJakoHotovou();

        List<String> radky = PrehledTerminu.otevrenePolozky(
                List.of(java, prezentace, domaciUloha, matematika, esej), dnes);

        assertEquals(List.of(
                "Po termínu",
                "  #3 Osobní úkol | Domácí úloha | 06.12.2026",
                "Dnes a dalších 7 dní",
                "  #1 Zkouška | Programování v Javě | 10.12.2026",
                "  #2 Týmový úkol | Prezentace | 11.12.2026",
                "     Odpovídá Klára | Zatím bez příspěvku",
                "Později",
                "  #4 Zkouška | Matematika | 18.12.2026"), radky);
    }

    @Test
    void tymovyUkolMimoTentoTydenNemaRadekOdpovida() {
        ClenTymu klara = new ClenTymu(1, "Klára");
        TymovyUkol poTerminu = new TymovyUkol(1, "Starý", dnes.minusDays(1), klara);
        TymovyUkol pozdeji = new TymovyUkol(2, "Vzdálený", dnes.plusDays(8), klara);

        List<String> radky = PrehledTerminu.otevrenePolozky(List.of(poTerminu, pozdeji), dnes);

        assertEquals(List.of(
                "Po termínu",
                "  #1 Týmový úkol | Starý | 06.12.2026",
                "Později",
                "  #2 Týmový úkol | Vzdálený | 15.12.2026"), radky);
    }

    @Test
    void prazdnyPrehledBezOtevrenychPolozek() {
        OsobniUkol hotovy = new OsobniUkol(1, "Hotový", dnes);
        hotovy.oznacJakoHotovou();

        assertEquals(List.of("Žádné otevřené položky."), PrehledTerminu.otevrenePolozky(List.of(), dnes));
        assertEquals(List.of("Žádné otevřené položky."), PrehledTerminu.otevrenePolozky(List.of(hotovy), dnes));
    }

    @Test
    void stavTymovehoUkoluBezPrispevku() {
        TymovyUkol ukol = new TymovyUkol(2, "Prezentace", dnes.plusDays(4), new ClenTymu(1, "Klára"));

        assertEquals("Odpovídá Klára | Zatím bez příspěvku", PrehledTerminu.stavTymovehoUkolu(ukol));
    }

    @Test
    void stavTymovehoUkoluUkazeDatumPoslednihoPrispevku() {
        ClenTymu klara = new ClenTymu(1, "Klára");
        ClenTymu tomas = new ClenTymu(2, "Tomáš");
        TymovyUkol ukol = new TymovyUkol(2, "Prezentace", dnes.plusDays(4), klara);
        ukol.pridejPrispevek(new Prispevek(tomas, LocalDate.of(2026, 12, 5), "Udělal jsem rešerši."));
        ukol.pridejPrispevek(new Prispevek(klara, dnes, "Připravila jsem osnovu prezentace."));

        assertEquals("Odpovídá Klára | Poslední příspěvek 07.12.2026", PrehledTerminu.stavTymovehoUkolu(ukol));
    }

    @Test
    void historieObsahujeHotovePolozkyIPrispevkyTymovehoUkolu() {
        ClenTymu eva = new ClenTymu(3, "Eva");
        OsobniUkol esej = new OsobniUkol(5, "Esej z ekonomie", LocalDate.of(2026, 12, 1));
        TymovyUkol analyza = new TymovyUkol(6, "Analýza požadavků", LocalDate.of(2026, 12, 4), eva);
        analyza.pridejPrispevek(new Prispevek(eva, LocalDate.of(2026, 12, 3),
                "Sepsala jsem požadavky; prošli jsme je spolu."));
        analyza.oznacJakoHotovou();
        esej.oznacJakoHotovou();
        Zkouska otevrena = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));

        List<String> radky = PrehledTerminu.historie(List.of(otevrena, analyza, esej));

        assertEquals(List.of(
                "  #5 Osobní úkol | Esej z ekonomie | 01.12.2026",
                "  #6 Týmový úkol | Analýza požadavků | 04.12.2026",
                "     03.12.2026 | Eva | Sepsala jsem požadavky; prošli jsme je spolu."), radky);
    }

    @Test
    void prazdnaHistorie() {
        Zkouska otevrena = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));

        assertEquals(List.of("Historie je prázdná."), PrehledTerminu.historie(List.of(otevrena)));
    }

    @Test
    void detailZkouskyMaJedenRadek() {
        Zkouska zkouska = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));

        assertEquals(List.of("#1 Programování v Javě | Otevřená | Termín 10.12.2026"),
                PrehledTerminu.detail(zkouska));
    }

    @Test
    void detailTymovehoUkoluSPrispevkyVPoradiZapisu() {
        ClenTymu klara = new ClenTymu(1, "Klára");
        ClenTymu tomas = new ClenTymu(2, "Tomáš");
        TymovyUkol ukol = new TymovyUkol(2, "Prezentace", LocalDate.of(2026, 12, 11), klara);
        ukol.pridejPrispevek(new Prispevek(klara, dnes, "Připravila jsem osnovu prezentace."));
        ukol.pridejPrispevek(new Prispevek(tomas, LocalDate.of(2026, 12, 5), "Doplnil jsem zdroje."));

        assertEquals(List.of(
                "#2 Prezentace | Otevřená | Termín 11.12.2026",
                "07.12.2026 | Klára | Připravila jsem osnovu prezentace.",
                "05.12.2026 | Tomáš | Doplnil jsem zdroje."), PrehledTerminu.detail(ukol));
    }

    @Test
    void detailTymovehoUkoluBezPrispevku() {
        TymovyUkol ukol = new TymovyUkol(2, "Prezentace", LocalDate.of(2026, 12, 11), new ClenTymu(1, "Klára"));

        assertEquals(List.of(
                "#2 Prezentace | Otevřená | Termín 11.12.2026",
                "Zatím bez příspěvku"), PrehledTerminu.detail(ukol));
    }

    @Test
    void detailHotovePolozky() {
        OsobniUkol esej = new OsobniUkol(5, "Esej z ekonomie", LocalDate.of(2026, 12, 1));
        esej.oznacJakoHotovou();

        assertEquals(List.of("#5 Esej z ekonomie | Hotová | Termín 01.12.2026"), PrehledTerminu.detail(esej));
    }
}
