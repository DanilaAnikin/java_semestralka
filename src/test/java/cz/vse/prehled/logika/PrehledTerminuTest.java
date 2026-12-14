package cz.vse.prehled.logika;

import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.StudijniPolozka;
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
}
