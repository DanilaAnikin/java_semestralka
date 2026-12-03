package cz.vse.prehled.ui;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    @Test
    void uvitaniObsahujeNazevADnesniDatum() {
        String text = Menu.uvitani(LocalDate.of(2026, 12, 3));
        assertTrue(text.contains("Studijní a týmový přehled"));
        assertTrue(text.contains("Dnes je 03.12.2026"));
    }

    @Test
    void platnaVolbaSePrevedeNaCislo() {
        assertEquals(3, Menu.parsujVolbu(" 3 "));
    }

    @Test
    void hraniceNulaASestJsouPlatne() {
        assertEquals(0, Menu.parsujVolbu("0"));
        assertEquals(6, Menu.parsujVolbu("6"));
    }

    @Test
    void textMistoCislaHodiChybu() {
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> Menu.parsujVolbu("abc"));
        assertEquals("Zadej číslo 0–6.", chyba.getMessage());
    }

    @Test
    void cisloMimoRozsahHodiChybu() {
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> Menu.parsujVolbu("7"));
        assertEquals("Volba musí být 0–6.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Menu.parsujVolbu("-1"));
    }
}
