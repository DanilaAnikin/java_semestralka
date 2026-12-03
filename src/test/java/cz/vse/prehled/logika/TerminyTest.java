package cz.vse.prehled.logika;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TerminyTest {
    private final LocalDate dnes = LocalDate.of(2026, 12, 7);

    @Test
    void vcerejsiTerminJePoTerminu() {
        assertEquals(Skupina.PO_TERMINU, Terminy.zarad(dnes.minusDays(1), dnes));
    }

    @Test
    void dnesniTerminJeTentoTyden() {
        assertEquals(Skupina.TENTO_TYDEN, Terminy.zarad(dnes, dnes));
    }

    @Test
    void terminZaSedmDniJeTentoTyden() {
        assertEquals(Skupina.TENTO_TYDEN, Terminy.zarad(dnes.plusDays(7), dnes));
    }

    @Test
    void terminZaOsmDniJePozdeji() {
        assertEquals(Skupina.POZDEJI, Terminy.zarad(dnes.plusDays(8), dnes));
    }

    @Test
    void parsujPlatneDatum() {
        assertEquals(LocalDate.of(2026, 12, 10), Terminy.parsuj("10.12.2026"));
    }

    @Test
    void parsujNeexistujiciDatumHodiVyjimku() {
        assertThrows(IllegalArgumentException.class, () -> Terminy.parsuj("31.02.2026"));
    }

    @Test
    void parsujNeplatnyTextHodiVyjimku() {
        assertThrows(IllegalArgumentException.class, () -> Terminy.parsuj("abc"));
    }
}
