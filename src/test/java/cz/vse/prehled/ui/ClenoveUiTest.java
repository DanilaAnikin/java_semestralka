package cz.vse.prehled.ui;

import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidenceTymu;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClenoveUiTest {

    @Test
    void vypisePrazdnySeznamPridaClenaAPakHoZobrazi() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        String vstup = String.join(System.lineSeparator(), "1", "   ", "Klára", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(new Scanner(vstup), new PrintStream(vystup, true, StandardCharsets.UTF_8), evidence, evidenceTymu);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zatím nejsou evidováni žádní členové."));
        assertTrue(text.contains("Jméno je povinné."));
        assertTrue(text.contains("Člen přidán: #1 Klára"));
        assertTrue(text.contains("  #1 Klára"));
        assertEquals(1, evidence.getVsichni().size());
        assertEquals("Klára", evidence.najdi(1).getJmeno());
    }

    @Test
    void neplatnaPodvolbaVypiseChybuAPokracuje() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        String vstup = String.join(System.lineSeparator(), "9", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(new Scanner(vstup), new PrintStream(vystup, true, StandardCharsets.UTF_8), evidence, evidenceTymu);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej číslo 0–3."));
        assertTrue(evidence.getVsichni().isEmpty());
    }

    @Test
    void odstraneniClenaOsetriChybnyVstupAPakClenaOdebere() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        evidence.pridej("Klára");
        String vstup = String.join(System.lineSeparator(), "2", "abc", "99", "1", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(new Scanner(vstup), new PrintStream(vystup, true, StandardCharsets.UTF_8), evidence, evidenceTymu);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej platné číslo člena."));
        assertTrue(text.contains("Člen s tímto číslem neexistuje."));
        assertTrue(text.contains("Člen odstraněn: #1 Klára"));
        assertTrue(evidence.getVsichni().isEmpty());
    }

    @Test
    void odstraneniVPrazdnemSeznamuVypiseZpravu() {
        EvidenceClenu evidence = new EvidenceClenu();
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        String vstup = String.join(System.lineSeparator(), "2", "0") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(new Scanner(vstup), new PrintStream(vystup, true, StandardCharsets.UTF_8), evidence, evidenceTymu);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Není koho odstranit."));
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
        String vstup = String.join(
                System.lineSeparator(),
                "2", "1", "x", "n",
                "2", "1", "y",
                "0"
        ) + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        ClenoveUi.spust(new Scanner(vstup), new PrintStream(vystup, true, StandardCharsets.UTF_8), evidence, evidenceTymu);

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("  #1 Klára [A, B]"));
        assertTrue(text.contains("Pozor: #1 Klára je členem aktivních týmů: A, B."));
        assertTrue(text.contains("Zadej Y nebo N."));
        assertTrue(text.contains("Odstranění zrušeno."));
        assertTrue(text.contains("Člen odstraněn: #1 Klára"));
        assertTrue(evidence.getVsichni().isEmpty());
        assertFalse(evidenceTymu.najdi("A").obsahujeClena(1));
        assertFalse(evidenceTymu.najdi("B").obsahujeClena(1));
    }
}
