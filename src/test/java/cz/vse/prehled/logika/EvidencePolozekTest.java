package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvidencePolozekTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);
    private final ClenTymu klara = new ClenTymu(1, "Klára");

    @Test
    void novaEvidenceJePrazdna() {
        EvidencePolozek evidence = new EvidencePolozek();

        assertTrue(evidence.getVsechny().isEmpty());
    }

    @Test
    void cislovaniJdeOdJednePresVsechnyTypy() {
        EvidencePolozek evidence = new EvidencePolozek();

        Zkouska zkouska = evidence.pridejZkousku("Programování v Javě", dnes.plusDays(3));
        OsobniUkol osobni = evidence.pridejOsobniUkol("Domácí úloha", dnes.minusDays(1));
        TymovyUkol tymovy = evidence.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);

        assertEquals(1, zkouska.getCislo());
        assertEquals(2, osobni.getCislo());
        assertEquals(3, tymovy.getCislo());
        assertEquals(List.of(zkouska, osobni, tymovy), evidence.getVsechny());
    }

    @Test
    void pridanaPolozkaMaZadanyNazevATerminAJeOtevrena() {
        EvidencePolozek evidence = new EvidencePolozek();
        LocalDate termin = dnes.plusDays(3);

        Zkouska zkouska = evidence.pridejZkousku("Programování v Javě", termin);

        assertEquals("Programování v Javě", zkouska.getNazev());
        assertEquals(termin, zkouska.getTermin());
        assertFalse(zkouska.isHotova());
    }

    @Test
    void tymovyUkolDostaneOdpovedneho() {
        EvidencePolozek evidence = new EvidencePolozek();

        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);

        assertSame(klara, ukol.getOdpovedny());
    }

    @Test
    void nazevSeOrizneUVsechTypu() {
        EvidencePolozek evidence = new EvidencePolozek();

        Zkouska zkouska = evidence.pridejZkousku("  Matematika  ", dnes);
        OsobniUkol osobni = evidence.pridejOsobniUkol("  Esej  ", dnes);
        TymovyUkol tymovy = evidence.pridejTymovyUkol("  Prezentace  ", dnes, klara);

        assertEquals("Matematika", zkouska.getNazev());
        assertEquals("Esej", osobni.getNazev());
        assertEquals("Prezentace", tymovy.getNazev());
    }

    @Test
    void prazdnyNazevHodiVyjimkuANeposuneCislovani() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejZkousku("   ", dnes));
        assertEquals("Název je povinný.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejOsobniUkol(null, dnes));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejTymovyUkol("", dnes, klara));

        Zkouska prvni = evidence.pridejZkousku("Matematika", dnes);
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void chybejiciTerminHodiVyjimkuANeposuneCislovani() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejOsobniUkol("Esej", null));
        assertEquals("Termín je povinný.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejZkousku("Matematika", null));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejTymovyUkol("Prezentace", null, klara));

        OsobniUkol prvni = evidence.pridejOsobniUkol("Esej", dnes);
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void chybejiciOdpovednyHodiVyjimkuANeposuneCislovani() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejTymovyUkol("Prezentace", dnes, null));
        assertEquals("Odpovědný člen je povinný.", chyba.getMessage());

        TymovyUkol prvni = evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void najdiVratiStejnyObjektPodleCisla() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska zkouska = evidence.pridejZkousku("Matematika", dnes);
        TymovyUkol tymovy = evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        assertSame(zkouska, evidence.najdi(1));
        assertSame(tymovy, evidence.najdi(2));
    }

    @Test
    void najdiNeexistujiciCisloHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> evidence.najdi(99));
        assertEquals("Položka s tímto číslem neexistuje.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(0));
        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(-1));
    }

    @Test
    void najdiVPrazdneEvidenciHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();

        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(1));
    }

    @Test
    void getVsechnyNejdeMenit() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska zkouska = evidence.pridejZkousku("Matematika", dnes);
        List<StudijniPolozka> vsechny = evidence.getVsechny();

        assertThrows(UnsupportedOperationException.class, () -> vsechny.add(zkouska));
        assertThrows(UnsupportedOperationException.class, () -> vsechny.remove(0));
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void drivePoskytnutySeznamSeUpravamiEvidenceNezmeni() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);
        List<StudijniPolozka> predPridanim = evidence.getVsechny();

        evidence.pridejOsobniUkol("Esej", dnes);

        assertEquals(1, predPridanim.size());
        assertEquals(2, evidence.getVsechny().size());
    }
}
