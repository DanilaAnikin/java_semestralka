package cz.vse.prehled.ui;

import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidenceTymu;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TymyUiTest {

    @Test
    void vytvoreniTymuBezClenuISOkamzitymPridanimClenu() {
        EvidenceClenu evidenceClenu = new EvidenceClenu();
        evidenceClenu.pridej("Klára");
        evidenceClenu.pridej("Petr");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(
                System.lineSeparator(),
                "1", "Webová prezentace", "n",
                "1", "Databáze", "y", "1", "1", "2", "0",
                "0"
        ) + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        TymyUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidenceClenu,
                evidenceTymu,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Tým vytvořen: A - Webová prezentace"));
        assertTrue(text.contains("A - Webová prezentace (bez členů)"));
        assertTrue(text.contains("Člen #1 už v týmu B je."));
        assertTrue(text.contains("B - Databáze (členové: #1 Klára, #2 Petr)"));
        assertTrue(evidenceTymu.najdi("A").getCislaClenu().isEmpty());
        assertEquals(2, evidenceTymu.najdi("B").getCislaClenu().size());
        assertEquals(4, pocetUlozeni.get());
    }

    @Test
    void odstraneniNeprazdnehoTymuVyzadujePotvrzeni() {
        EvidenceClenu evidenceClenu = new EvidenceClenu();
        evidenceClenu.pridej("Klára");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        evidenceTymu.vytvor("Webová prezentace");
        evidenceTymu.pridejClena("A", 1, evidenceClenu);
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(
                System.lineSeparator(),
                "3", "a", "n",
                "3", "a", "y",
                "0"
        ) + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        TymyUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidenceClenu,
                evidenceTymu,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Pozor: tým A - Webová prezentace má členy: #1 Klára."));
        assertTrue(text.contains("Odstranění zrušeno."));
        assertTrue(text.contains("Tým odstraněn: A - Webová prezentace"));
        assertTrue(evidenceTymu.getVsichni().isEmpty());
        assertEquals(1, evidenceClenu.getVsichni().size());
        assertEquals(1, pocetUlozeni.get());
    }

    @Test
    void odebraniClenaZTymuVPodmenu() {
        EvidenceClenu evidenceClenu = new EvidenceClenu();
        evidenceClenu.pridej("Klára");
        EvidenceTymu evidenceTymu = new EvidenceTymu();
        evidenceTymu.vytvor("Projekt A");
        evidenceTymu.pridejClena("A", 1, evidenceClenu);
        AtomicInteger pocetUlozeni = new AtomicInteger();
        String vstup = String.join(
                System.lineSeparator(),
                "2", "a", "2", "1", "0",
                "0"
        ) + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        TymyUi.spust(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                evidenceClenu,
                evidenceTymu,
                pocetUlozeni::incrementAndGet
        );

        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Člen #1 odebrán z týmu A."));
        assertFalse(evidenceTymu.najdi("A").obsahujeClena(1));
        assertEquals(1, pocetUlozeni.get());
    }
}
