package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvidenceClenuTest {

    @Test
    void novaEvidenceJePrazdna() {
        EvidenceClenu evidence = new EvidenceClenu();
        assertTrue(evidence.getVsichni().isEmpty());
    }

    @Test
    void pridejPrideliPostupnaCislaAOrizneMezery() {
        EvidenceClenu evidence = new EvidenceClenu();
        ClenTymu prvni = evidence.pridej("  Klára  ");
        ClenTymu druhy = evidence.pridej("Petr");

        assertEquals(1, prvni.getCislo());
        assertEquals("Klára", prvni.getJmeno());
        assertEquals(2, druhy.getCislo());
        assertEquals("Petr", druhy.getJmeno());

        List<ClenTymu> vsichni = evidence.getVsichni();
        assertEquals(2, vsichni.size());
        assertSame(prvni, vsichni.get(0));
        assertSame(druhy, vsichni.get(1));
    }

    @Test
    void najdiVratiClenaPodleCisla() {
        EvidenceClenu evidence = new EvidenceClenu();
        ClenTymu klara = evidence.pridej("Klára");

        assertSame(klara, evidence.najdi(1));
    }

    @Test
    void najdiNeexistujiciCisloHodiVyjimku() {
        EvidenceClenu evidence = new EvidenceClenu();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> evidence.najdi(99));
        assertEquals("Člen s tímto číslem neexistuje.", chyba.getMessage());
    }

    @Test
    void pridejPrazdneJmenoHodiVyjimkuANeposuneCislovani() {
        EvidenceClenu evidence = new EvidenceClenu();

        assertThrows(IllegalArgumentException.class, () -> evidence.pridej("   "));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridej(null));

        ClenTymu prvni = evidence.pridej("Klára");
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsichni().size());
    }

    @Test
    void odstranOdebereClenaANepouzijeZnovuJehoCislo() {
        EvidenceClenu evidence = new EvidenceClenu();
        ClenTymu klara = evidence.pridej("Klára");
        evidence.pridej("Petr");

        ClenTymu odstraneny = evidence.odstran(1);

        assertSame(klara, odstraneny);
        assertEquals(1, evidence.getVsichni().size());
        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(1));

        ClenTymu treti = evidence.pridej("Jana");
        assertEquals(3, treti.getCislo());
    }

    @Test
    void odstranNeexistujiciCisloHodiVyjimku() {
        EvidenceClenu evidence = new EvidenceClenu();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> evidence.odstran(5));
        assertEquals("Člen s tímto číslem neexistuje.", chyba.getMessage());
    }
}
