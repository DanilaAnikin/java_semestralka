package cz.vse.prehled.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PrispevekTest {

    @Test
    void clenTymuSPrazdnymJmenemHodiVyjimku() {
        assertThrows(IllegalArgumentException.class, () -> new ClenTymu(1, "  "));
    }

    @Test
    void prispevekSPrazdnymPopisemHodiVyjimku() {
        ClenTymu klara = new ClenTymu(1, "Klára");
        LocalDate datum = LocalDate.of(2026, 12, 7);
        assertThrows(IllegalArgumentException.class, () -> new Prispevek(klara, datum, "  "));
    }

    @Test
    void getAutorVratiStejnyObjektClena() {
        ClenTymu klara = new ClenTymu(1, "Klára");
        Prispevek prispevek = new Prispevek(klara, LocalDate.of(2026, 12, 7), "Připravila jsem osnovu prezentace.");
        assertSame(klara, prispevek.getAutor());
    }

    @Test
    void toStringVratiDatumJmenoAPopis() {
        Prispevek prispevek = new Prispevek(new ClenTymu(1, "Klára"), LocalDate.of(2026, 12, 7), "Připravila jsem osnovu prezentace.");
        assertEquals("07.12.2026 | Klára | Připravila jsem osnovu prezentace.", prispevek.toString());
    }
}
