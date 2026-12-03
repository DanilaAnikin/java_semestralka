package cz.vse.prehled.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudijniPolozkaTest {

    @Test
    void novaZkouskaNeniHotova() {
        Zkouska zkouska = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));

        assertFalse(zkouska.isHotova());
    }

    @Test
    void poOznaceniJeHotovaATerminZustaneStejny() {
        LocalDate termin = LocalDate.of(2026, 12, 10);
        Zkouska zkouska = new Zkouska(1, "Programování v Javě", termin);

        zkouska.oznacJakoHotovou();

        assertTrue(zkouska.isHotova());
        assertEquals(termin, zkouska.getTermin());
    }

    @Test
    void druheOznaceniJakoHotoveHodiVyjimku() {
        Zkouska zkouska = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));
        zkouska.oznacJakoHotovou();

        assertThrows(IllegalStateException.class, zkouska::oznacJakoHotovou);
    }

    @Test
    void prazdnyNazevHodiVyjimku() {
        assertThrows(IllegalArgumentException.class,
                () -> new Zkouska(1, "  ", LocalDate.of(2026, 12, 10)));
    }

    @Test
    void toStringVraciOcekavanyText() {
        Zkouska zkouska = new Zkouska(1, "Programování v Javě", LocalDate.of(2026, 12, 10));

        assertEquals("#1 Zkouška | Programování v Javě | 10.12.2026", zkouska.toString());
    }
}
