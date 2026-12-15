package cz.vse.prehled.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TymovyUkolTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);
    private final ClenTymu klara = new ClenTymu(1, "Klára");
    private final ClenTymu tomas = new ClenTymu(2, "Tomáš");

    private TymovyUkol vytvorUkol() {
        return new TymovyUkol(2, "Prezentace", LocalDate.of(2026, 12, 11), klara);
    }

    @Test
    void typJeTymovyUkol() {
        assertEquals("Týmový úkol", vytvorUkol().getTyp());
    }

    @Test
    void toStringVraciOcekavanyText() {
        assertEquals("#2 Týmový úkol | Prezentace | 11.12.2026", vytvorUkol().toString());
    }

    @Test
    void getOdpovednyVratiStejnyObjektClena() {
        assertSame(klara, vytvorUkol().getOdpovedny());
    }

    @Test
    void bezOdpovednehoClenaHodiVyjimku() {
        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> new TymovyUkol(2, "Prezentace", LocalDate.of(2026, 12, 11), null));

        assertEquals("Odpovědný člen je povinný.", chyba.getMessage());
    }

    @Test
    void novyUkolNemaZadnePrispevkyAPosledniPrispevekJePrazdny() {
        TymovyUkol ukol = vytvorUkol();

        assertTrue(ukol.getPrispevky().isEmpty());
        assertTrue(ukol.getPosledniPrispevek().isEmpty());
    }

    @Test
    void prispevkyJsouVPoradiZapisu() {
        TymovyUkol ukol = vytvorUkol();
        Prispevek prvni = new Prispevek(klara, dnes, "Osnova.");
        Prispevek druhy = new Prispevek(tomas, dnes.minusDays(3), "Podklady.");

        ukol.pridejPrispevek(prvni);
        ukol.pridejPrispevek(druhy);

        assertEquals(List.of(prvni, druhy), ukol.getPrispevky());
    }

    @Test
    void posledniPrispevekJeNejposledneZapsanyIKdyzMaStarsiDatum() {
        TymovyUkol ukol = vytvorUkol();
        Prispevek prvni = new Prispevek(klara, dnes, "Osnova.");
        Prispevek druhy = new Prispevek(tomas, dnes.minusDays(3), "Podklady.");
        ukol.pridejPrispevek(prvni);
        ukol.pridejPrispevek(druhy);

        assertSame(druhy, ukol.getPosledniPrispevek().orElseThrow());
    }

    @Test
    void seznamPrispevkuNejdeMenit() {
        TymovyUkol ukol = vytvorUkol();
        Prispevek prispevek = new Prispevek(klara, dnes, "Osnova.");
        ukol.pridejPrispevek(prispevek);
        List<Prispevek> prispevky = ukol.getPrispevky();

        assertThrows(UnsupportedOperationException.class, () -> prispevky.add(prispevek));
        assertThrows(UnsupportedOperationException.class, () -> prispevky.remove(0));
        assertThrows(UnsupportedOperationException.class, prispevky::clear);
        assertEquals(1, ukol.getPrispevky().size());
    }

    @Test
    void pridaniPrispevkuNezmeniStavUkolu() {
        TymovyUkol ukol = vytvorUkol();

        ukol.pridejPrispevek(new Prispevek(klara, dnes, "Osnova."));

        assertFalse(ukol.isHotova());
        assertEquals(LocalDate.of(2026, 12, 11), ukol.getTermin());
    }

    @Test
    void nullPrispevekHodiVyjimkuANeZmeniSeznam() {
        TymovyUkol ukol = vytvorUkol();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> ukol.pridejPrispevek(null));

        assertEquals("Příspěvek je povinný.", chyba.getMessage());
        assertTrue(ukol.getPrispevky().isEmpty());
    }

    @Test
    void kHotovemuUkoluNelzePridatPrispevek() {
        TymovyUkol ukol = vytvorUkol();
        ukol.oznacJakoHotovou();

        IllegalStateException chyba = assertThrows(IllegalStateException.class,
                () -> ukol.pridejPrispevek(new Prispevek(klara, dnes, "Osnova.")));

        assertEquals("Úkol je hotový, příspěvek už nelze přidat.", chyba.getMessage());
        assertTrue(ukol.getPrispevky().isEmpty());
    }

    @Test
    void prispevkyZustanouPoDokonceniUkolu() {
        TymovyUkol ukol = vytvorUkol();
        Prispevek prispevek = new Prispevek(klara, dnes, "Osnova.");
        ukol.pridejPrispevek(prispevek);

        ukol.oznacJakoHotovou();

        assertTrue(ukol.isHotova());
        assertEquals(List.of(prispevek), ukol.getPrispevky());
        assertSame(prispevek, ukol.getPosledniPrispevek().orElseThrow());
    }
}
