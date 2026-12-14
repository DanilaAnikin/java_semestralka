package cz.vse.prehled;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MainTest {

    @Test
    void pevneDatumNastaviHodinyNaTenDen() {
        Clock hodiny = Main.vytvorHodiny("07.12.2026");

        assertEquals(LocalDate.of(2026, 12, 7), LocalDate.now(hodiny));
    }

    @Test
    void bezDataSePouzijiSystemoveHodiny() {
        assertEquals(Clock.systemDefaultZone(), Main.vytvorHodiny(null));
        assertEquals(Clock.systemDefaultZone(), Main.vytvorHodiny("  "));
    }

    @Test
    void neplatneDatumJeChyba() {
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> Main.vytvorHodiny("31.02.2026"));

        assertEquals("Neplatné datum, zadej ho ve tvaru DD.MM.RRRR.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Main.vytvorHodiny("2026-12-07"));
    }
}
