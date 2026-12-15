package cz.vse.prehled.ui;

import cz.vse.prehled.data.Ukladani;
import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.model.ClenTymu;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClenoveUiTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);

    @Test
    void vypisePrazdnySeznamPridaClenaAPakHoZobrazi() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(System.lineSeparator(), "1", "   ", "Klára", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zatím nejsou evidováni žádní členové."));
        assertTrue(text.contains("Jméno je povinné."));
        assertTrue(text.contains("Člen přidán: #1 Klára"));
        assertTrue(text.contains("  #1 Klára"));
        assertEquals(1, evidence.getVsichni().size());
        assertEquals("Klára", evidence.najdi(1).getJmeno());
        assertEquals(1, pocetUlozeni.get());
    }

    @Test
    void neplatnaPodvolbaVypiseChybuAPokracuje() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(System.lineSeparator(), "9", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej číslo 0–3."));
        assertTrue(evidence.getVsichni().isEmpty());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void odstraneniClenaOsetriChybnyVstupAPakClenaOdebere() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        AtomicInteger pocetUlozeni = new AtomicInteger();
        evidence.pridej("Klára");
        String vstup = String.join(System.lineSeparator(), "2", "abc", "99", "1", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej platné číslo člena."));
        assertTrue(text.contains("Člen s tímto číslem neexistuje."));
        assertTrue(text.contains("Člen odstraněn: #1 Klára"));
        assertTrue(evidence.getVsichni().isEmpty());
        assertEquals(1, pocetUlozeni.get());
    }

    @Test
    void odstraneniVPrazdnemSeznamuVypiseZpravu() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(System.lineSeparator(), "2", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Není koho odstranit."));
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void zobraziTymyUClenaAVyzadaPotvrzeniPriOdstraneniClenaVTymu() {
        EvidenceClenu evidence = new EvidenceClenu();
        evidence.pridej("Klára");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        evidenceTymu.vytvor("Webová prezentace");
        evidenceTymu.vytvor("Databáze");
        evidenceTymu.pridejClena("A", 1, evidence);
        evidenceTymu.pridejClena("B", 1, evidence);
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(
                System.lineSeparator(),
                "2", "1", "x", "n",
                "2", "1", "y",
                "0"
        ) + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("  #1 Klára [A, B]"));
        assertTrue(text.contains("Pozor: #1 Klára je členem aktivních týmů: A, B."));
        assertTrue(text.contains("Zadej Y nebo N."));
        assertTrue(text.contains("Odstranění zrušeno."));
        assertTrue(text.contains("Člen odstraněn: #1 Klára"));
        assertTrue(evidence.getVsichni().isEmpty());
        assertFalse(evidenceTymu.najdi("A").obsahujeClena(1));
        assertFalse(evidenceTymu.najdi("B").obsahujeClena(1));
        assertEquals(1, pocetUlozeni.get());
    }

    @Test
    void odstraneniClenaOdpovednehoZaTymovyUkolJeBlokovanoPredVarovanimOTymech() {
        EvidenceClenu evidence = new EvidenceClenu();
        ClenTymu klara = evidence.pridej("Klára");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        evidenceTymu.vytvor("Webová prezentace");
        evidenceTymu.pridejClena("A", 1, evidence);
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        evidencePolozek.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(System.lineSeparator(), "2", "1", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Člena nelze odstranit, je odpovědný za týmový úkol nebo má příspěvky."));
        assertFalse(text.contains("Pozor:"));
        assertEquals(1, evidence.getVsichni().size());
        assertTrue(evidenceTymu.najdi("A").obsahujeClena(1));
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void odstraneniAutoraPrispevkuJeBlokovano() {
        EvidenceClenu evidence = new EvidenceClenu();
        ClenTymu klara = evidence.pridej("Klára");
        ClenTymu tomas = evidence.pridej("Tomáš");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        evidencePolozek.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);
        evidencePolozek.pridejPrispevek(1, tomas, dnes, "Doplnil jsem zdroje.");
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(System.lineSeparator(), "2", "2", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Člena nelze odstranit, je odpovědný za týmový úkol nebo má příspěvky."));
        assertEquals(2, evidence.getVsichni().size());
        assertEquals(0, pocetUlozeni.get());
    }

    @Test
    void chybaUkladaniOznamiChybuMistoPotvrzeni() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        EvidencePolozek evidencePolozek = new EvidencePolozek();
        Ukladani selhavajici = () -> {
            throw new IOException("disk plný");
        };
        String vstup = String.join(System.lineSeparator(), "1", "Klára", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidence,
                evidenceTymu,
                evidencePolozek,
                selhavajici
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Změnu se nepodařilo uložit: disk plný"));
        assertFalse(text.contains("Člen přidán: #1 Klára"));
    }
}
