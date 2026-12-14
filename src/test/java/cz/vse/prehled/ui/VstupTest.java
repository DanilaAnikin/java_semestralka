package cz.vse.prehled.ui;

import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.model.ClenTymu;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VstupTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);

    @Test
    void radekOrizneMezeryAVypiseVyzvu() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        Optional<String> vysledek = Vstup.radek(
                new Scanner("  Ahoj  " + System.lineSeparator()),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Volba"
        );

        assertEquals(Optional.of("Ahoj"), vysledek);
        assertEquals("Volba > ", vystup.toString(StandardCharsets.UTF_8));
    }

    @Test
    void radekNaKonciVstupuVratiEmptyAOdradkuje() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        Optional<String> vysledek = Vstup.radek(
                new Scanner(""),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Volba"
        );

        assertTrue(vysledek.isEmpty());
        assertEquals("Volba > \n", vystup.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }

    @Test
    void cisloOpraviChybnyIZapornyVstupAVratiKladneCislo() {
        String vstup = String.join(System.lineSeparator(), "abc", "-3", " 7 ") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        Optional<Integer> vysledek = Vstup.cislo(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Číslo (0 pro zpět)"
        );

        assertEquals(Optional.of(7), vysledek);
        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej platné číslo."));
        assertTrue(text.contains("Zadej kladné číslo nebo 0 pro zpět."));
    }

    @Test
    void cisloNulaAKonecVstupuVratiEmpty() {
        ByteArrayOutputStream vystupNula = new ByteArrayOutputStream();
        assertTrue(Vstup.cislo(
                new Scanner("0" + System.lineSeparator()),
                new PrintStream(vystupNula, true, StandardCharsets.UTF_8),
                "Číslo (0 pro zpět)"
        ).isEmpty());

        ByteArrayOutputStream vystupKonec = new ByteArrayOutputStream();
        assertTrue(Vstup.cislo(
                new Scanner(""),
                new PrintStream(vystupKonec, true, StandardCharsets.UTF_8),
                "Číslo (0 pro zpět)"
        ).isEmpty());
        assertEquals("Číslo (0 pro zpět) > \n", vystupKonec.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }

    @Test
    void vyberPoOpraveNeexistujicihoCislaVratiClena() {
        EvidenceClenu clenove = new EvidenceClenu();
        ClenTymu klara = clenove.pridej("Klára");
        String vstup = String.join(System.lineSeparator(), "abc", "99", "1") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        Optional<ClenTymu> vysledek = Vstup.vyber(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Číslo člena (0 pro zpět)",
                clenove::najdi
        );

        assertEquals(Optional.of(klara), vysledek);
        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Zadej platné číslo."));
        assertTrue(text.contains("Člen s tímto číslem neexistuje."));
    }

    @Test
    void vyberNulaAKonecVstupuVratiEmpty() {
        EvidenceClenu clenove = new EvidenceClenu();
        clenove.pridej("Klára");

        ByteArrayOutputStream vystupNula = new ByteArrayOutputStream();
        assertTrue(Vstup.vyber(
                new Scanner("0" + System.lineSeparator()),
                new PrintStream(vystupNula, true, StandardCharsets.UTF_8),
                "Číslo člena (0 pro zpět)",
                clenove::najdi
        ).isEmpty());

        ByteArrayOutputStream vystupKonec = new ByteArrayOutputStream();
        assertTrue(Vstup.vyber(
                new Scanner(""),
                new PrintStream(vystupKonec, true, StandardCharsets.UTF_8),
                "Číslo člena (0 pro zpět)",
                clenove::najdi
        ).isEmpty());
    }

    @Test
    void textOpraviPrazdnyVstupABereNuluJakoText() {
        String vstup = String.join(System.lineSeparator(), "   ", "  Prezentace  ") + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        Optional<String> vysledek = Vstup.text(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Název",
                "Název je povinný."
        );

        assertEquals(Optional.of("Prezentace"), vysledek);
        assertTrue(vystup.toString(StandardCharsets.UTF_8).contains("Název je povinný."));

        ByteArrayOutputStream vystupNula = new ByteArrayOutputStream();
        assertEquals(Optional.of("0"), Vstup.text(
                new Scanner("0" + System.lineSeparator()),
                new PrintStream(vystupNula, true, StandardCharsets.UTF_8),
                "Název",
                "Název je povinný."
        ));
    }

    @Test
    void textNaKonciVstupuVratiEmpty() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        assertTrue(Vstup.text(
                new Scanner(""),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Název",
                "Název je povinný."
        ).isEmpty());
        assertEquals("Název > \n", vystup.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }

    @Test
    void datumOpraviChybnyVstupAPrevedePlatneDatum() {
        String vstup = String.join(System.lineSeparator(), "", "31.02.2026", "abc", "07.12.2026")
                + System.lineSeparator();
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();

        Optional<LocalDate> vysledek = Vstup.datum(
                new Scanner(vstup),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Termín (DD.MM.RRRR)"
        );

        assertEquals(Optional.of(dnes), vysledek);
        String text = vystup.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Datum je povinné."));
        assertTrue(text.contains("Neplatné datum, zadej ho ve tvaru DD.MM.RRRR."));
    }

    @Test
    void datumNaKonciVstupuVratiEmpty() {
        ByteArrayOutputStream vystup = new ByteArrayOutputStream();
        assertTrue(Vstup.datum(
                new Scanner(""),
                new PrintStream(vystup, true, StandardCharsets.UTF_8),
                "Termín (DD.MM.RRRR)"
        ).isEmpty());
        assertEquals("Termín (DD.MM.RRRR) > \n", vystup.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }
}
