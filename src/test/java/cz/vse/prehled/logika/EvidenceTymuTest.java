package cz.vse.prehled.logika;

import cz.vse.prehled.model.PracovniTym;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvidenceTymuTest {

    @Test
    void generujKodPrechaziZaZNaDvojpismenneKody() {
        assertEquals("A", EvidenceTymu.generujKod(1));
        assertEquals("Z", EvidenceTymu.generujKod(26));
        assertEquals("AA", EvidenceTymu.generujKod(27));
        assertEquals("AB", EvidenceTymu.generujKod(28));
        assertEquals("AZ", EvidenceTymu.generujKod(52));
        assertEquals("BA", EvidenceTymu.generujKod(53));
        assertEquals("ZZ", EvidenceTymu.generujKod(702));
        assertEquals("AAA", EvidenceTymu.generujKod(703));
    }

    @Test
    void vytvorPrideliKodyANepouzijeZnovuSmazanyKod() {
        EvidenceTymu evidence = new EvidenceTymu();
        PracovniTym prvni = evidence.vytvor("Webová prezentace");
        PracovniTym druhy = evidence.vytvor("Analýza dat");

        assertEquals("A", prvni.getKod());
        assertEquals("A - Webová prezentace", prvni.toString());
        assertEquals("B", druhy.getKod());

        evidence.odstran("a");
        PracovniTym treti = evidence.vytvor("Testování");

        assertEquals("C", treti.getKod());
        assertEquals(2, evidence.getVsichni().size());
    }

    @Test
    void prazdnyCilHodiVyjimkuANeposuneKod() {
        EvidenceTymu evidence = new EvidenceTymu();

        assertThrows(IllegalArgumentException.class, () -> evidence.vytvor("   "));
        assertThrows(IllegalArgumentException.class, () -> evidence.vytvor(null));

        PracovniTym prvni = evidence.vytvor("Semestrálka");
        assertEquals("A", prvni.getKod());
    }

    @Test
    void najdiJeCaseInsensitiveAHodiChybuProNeexistujici() {
        EvidenceTymu evidence = new EvidenceTymu();
        evidence.vytvor("Projekt A");

        assertEquals("A", evidence.najdi(" a ").getKod());
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> evidence.najdi("Z"));
        assertEquals("Tým s tímto kódem neexistuje.", chyba.getMessage());
    }

    @Test
    void pridejAOdeberClenaOsetriDuplicituINeexistujicihoClena() {
        EvidenceClenu evidenceClenu = new EvidenceClenu();
        evidenceClenu.pridej("Klára");
        evidenceClenu.pridej("Petr");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        evidenceTymu.vytvor("Webová prezentace");
        evidenceTymu.vytvor("Databáze");

        evidenceTymu.pridejClena("a", 1, evidenceClenu);
        evidenceTymu.pridejClena("B", 1, evidenceClenu);
        evidenceTymu.pridejClena("A", 2, evidenceClenu);

        IllegalArgumentException duplicita = assertThrows(
                IllegalArgumentException.class,
                () -> evidenceTymu.pridejClena("a", 1, evidenceClenu)
        );
        assertEquals("Člen #1 už v týmu A je.", duplicita.getMessage());

        assertThrows(IllegalArgumentException.class, () -> evidenceTymu.pridejClena("A", 99, evidenceClenu));

        List<PracovniTym> tymyKlary = evidenceTymu.tymyClena(1);
        assertEquals(List.of("A", "B"), tymyKlary.stream().map(PracovniTym::getKod).toList());

        evidenceTymu.odeberClena("a", 2);
        assertFalse(evidenceTymu.najdi("A").obsahujeClena(2));
        assertThrows(IllegalArgumentException.class, () -> evidenceTymu.odeberClena("A", 2));

        evidenceTymu.odeberClenaZeVsechTymu(1);
        assertTrue(evidenceTymu.tymyClena(1).isEmpty());
    }
}
