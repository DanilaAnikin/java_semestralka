package cz.vse.prehled.logika;

import cz.vse.prehled.model.PracovniTym;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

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

    @Test
    void poradiKoduPrevedeKodyNaCisla() {
        assertEquals(1, EvidenceTymu.poradiKodu("A"));
        assertEquals(26, EvidenceTymu.poradiKodu("Z"));
        assertEquals(27, EvidenceTymu.poradiKodu("AA"));
        assertEquals(52, EvidenceTymu.poradiKodu("AZ"));
        assertEquals(53, EvidenceTymu.poradiKodu("BA"));
        assertEquals(703, EvidenceTymu.poradiKodu("AAA"));
    }

    @Test
    void poradiKoduNeplatnyKodHodiVyjimku() {
        for (String neplatny : List.of("", "a", "A1", "A ", "Á", "123")) {
            IllegalArgumentException chyba = assertThrows(
                    IllegalArgumentException.class,
                    () -> EvidenceTymu.poradiKodu(neplatny)
            );
            assertEquals("Neplatný kód týmu.", chyba.getMessage());
        }
        IllegalArgumentException nullChyba = assertThrows(
                IllegalArgumentException.class,
                () -> EvidenceTymu.poradiKodu(null)
        );
        assertEquals("Neplatný kód týmu.", nullChyba.getMessage());
    }

    @Test
    void poradiKoduAGenerujKodTvoriRoundTripProTisicKodu() {
        for (int n = 1; n <= 1000; n++) {
            assertEquals(n, EvidenceTymu.poradiKodu(EvidenceTymu.generujKod(n)));
        }
    }

    @Test
    void obnovPridaTymSClenyIBezClenuAPosuneDalsiPoradi() {
        EvidenceTymu evidence = new EvidenceTymu();
        PracovniTym d = evidence.obnov(" d ", "Webová prezentace", List.of(2, 1));
        PracovniTym prazdny = evidence.obnov("A", "Bez členů", List.of());

        assertEquals("D", d.getKod());
        assertEquals(Set.of(1, 2), d.getCislaClenu());
        assertEquals("A", prazdny.getKod());
        assertTrue(prazdny.getCislaClenu().isEmpty());
        assertEquals(5, evidence.getDalsiPoradi());
        assertEquals("E", evidence.vytvor("Nový tým").getKod());
    }

    @Test
    void obnovDuplicitniKodNeboClenHodiVyjimku() {
        EvidenceTymu evidence = new EvidenceTymu();
        evidence.obnov("A", "Projekt A", List.of(1));

        IllegalArgumentException duplicitniTym = assertThrows(
                IllegalArgumentException.class,
                () -> evidence.obnov("a", "Jiný cíl", List.of())
        );
        assertEquals("Tým A už existuje.", duplicitniTym.getMessage());

        IllegalArgumentException duplicitniClen = assertThrows(
                IllegalArgumentException.class,
                () -> evidence.obnov("B", "Projekt B", List.of(1, 1))
        );
        assertEquals("Člen #1 už v týmu B je.", duplicitniClen.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.najdi("B"));
    }

    @Test
    void nastavDalsiPoradiNastaviCitacAOdmitnePrilisMalouHodnotu() {
        EvidenceTymu evidence = new EvidenceTymu();
        IllegalArgumentException prazdnaChyba = assertThrows(
                IllegalArgumentException.class,
                () -> evidence.nastavDalsiPoradi(0)
        );
        assertEquals("Další pořadí týmu musí být alespoň 1.", prazdnaChyba.getMessage());

        evidence.obnov("C", "Projekt C", List.of());

        IllegalArgumentException malaChyba = assertThrows(
                IllegalArgumentException.class,
                () -> evidence.nastavDalsiPoradi(3)
        );
        assertEquals("Další pořadí týmu musí být alespoň 4.", malaChyba.getMessage());

        evidence.nastavDalsiPoradi(6);
        assertEquals(6, evidence.getDalsiPoradi());
        assertEquals("F", evidence.vytvor("Další").getKod());
    }
}
