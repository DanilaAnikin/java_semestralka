package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.Prispevek;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvidencePolozekTest {

    private final LocalDate dnes = LocalDate.of(2026, 12, 7);
    private final ClenTymu klara = new ClenTymu(1, "Klára");

    @Test
    void novaEvidenceJePrazdna() {
        EvidencePolozek evidence = new EvidencePolozek();

        assertTrue(evidence.getVsechny().isEmpty());
    }

    @Test
    void cislovaniJdeOdJednePresVsechnyTypy() {
        EvidencePolozek evidence = new EvidencePolozek();

        Zkouska zkouska = evidence.pridejZkousku("Programování v Javě", dnes.plusDays(3));
        OsobniUkol osobni = evidence.pridejOsobniUkol("Domácí úloha", dnes.minusDays(1));
        TymovyUkol tymovy = evidence.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);

        assertEquals(1, zkouska.getCislo());
        assertEquals(2, osobni.getCislo());
        assertEquals(3, tymovy.getCislo());
        assertEquals(List.of(zkouska, osobni, tymovy), evidence.getVsechny());
    }

    @Test
    void pridanaPolozkaMaZadanyNazevATerminAJeOtevrena() {
        EvidencePolozek evidence = new EvidencePolozek();
        LocalDate termin = dnes.plusDays(3);

        Zkouska zkouska = evidence.pridejZkousku("Programování v Javě", termin);

        assertEquals("Programování v Javě", zkouska.getNazev());
        assertEquals(termin, zkouska.getTermin());
        assertFalse(zkouska.isHotova());
    }

    @Test
    void tymovyUkolDostaneOdpovedneho() {
        EvidencePolozek evidence = new EvidencePolozek();

        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);

        assertSame(klara, ukol.getOdpovedny());
    }

    @Test
    void nazevSeOrizneUVsechTypu() {
        EvidencePolozek evidence = new EvidencePolozek();

        Zkouska zkouska = evidence.pridejZkousku("  Matematika  ", dnes);
        OsobniUkol osobni = evidence.pridejOsobniUkol("  Esej  ", dnes);
        TymovyUkol tymovy = evidence.pridejTymovyUkol("  Prezentace  ", dnes, klara);

        assertEquals("Matematika", zkouska.getNazev());
        assertEquals("Esej", osobni.getNazev());
        assertEquals("Prezentace", tymovy.getNazev());
    }

    @Test
    void prazdnyNazevHodiVyjimkuANeposuneCislovani() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejZkousku("   ", dnes));
        assertEquals("Název je povinný.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejOsobniUkol(null, dnes));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejTymovyUkol("", dnes, klara));

        Zkouska prvni = evidence.pridejZkousku("Matematika", dnes);
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void chybejiciTerminHodiVyjimkuANeposuneCislovani() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejOsobniUkol("Esej", null));
        assertEquals("Termín je povinný.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejZkousku("Matematika", null));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejTymovyUkol("Prezentace", null, klara));

        OsobniUkol prvni = evidence.pridejOsobniUkol("Esej", dnes);
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void chybejiciOdpovednyHodiVyjimkuANeposuneCislovani() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejTymovyUkol("Prezentace", dnes, null));
        assertEquals("Odpovědný člen je povinný.", chyba.getMessage());

        TymovyUkol prvni = evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        assertEquals(1, prvni.getCislo());
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void najdiVratiStejnyObjektPodleCisla() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska zkouska = evidence.pridejZkousku("Matematika", dnes);
        TymovyUkol tymovy = evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        assertSame(zkouska, evidence.najdi(1));
        assertSame(tymovy, evidence.najdi(2));
    }

    @Test
    void najdiNeexistujiciCisloHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class, () -> evidence.najdi(99));
        assertEquals("Položka s tímto číslem neexistuje.", chyba.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(0));
        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(-1));
    }

    @Test
    void najdiVPrazdneEvidenciHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();

        assertThrows(IllegalArgumentException.class, () -> evidence.najdi(1));
    }

    @Test
    void getVsechnyNejdeMenit() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska zkouska = evidence.pridejZkousku("Matematika", dnes);
        List<StudijniPolozka> vsechny = evidence.getVsechny();

        assertThrows(UnsupportedOperationException.class, () -> vsechny.add(zkouska));
        assertThrows(UnsupportedOperationException.class, () -> vsechny.remove(0));
        assertEquals(1, evidence.getVsechny().size());
    }

    @Test
    void drivePoskytnutySeznamSeUpravamiEvidenceNezmeni() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);
        List<StudijniPolozka> predPridanim = evidence.getVsechny();

        evidence.pridejOsobniUkol("Esej", dnes);

        assertEquals(1, predPridanim.size());
        assertEquals(2, evidence.getVsechny().size());
    }

    @Test
    void najdiOtevrenyTymovyUkolVratiOtevrenyUkol() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        assertSame(ukol, evidence.najdiOtevrenyTymovyUkol(2));
    }

    @Test
    void najdiOtevrenyTymovyUkolNeexistujiciCisloHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.najdiOtevrenyTymovyUkol(7));
        assertEquals("Položka s tímto číslem neexistuje.", chyba.getMessage());
    }

    @Test
    void najdiOtevrenyTymovyUkolUPolozkyKteraNeniTymovaHodiVyjimkuSeSkutecnymCislem() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        evidence.pridejZkousku("Matematika", dnes);
        evidence.pridejOsobniUkol("Esej", dnes);

        IllegalArgumentException zkouska = assertThrows(IllegalArgumentException.class,
                () -> evidence.najdiOtevrenyTymovyUkol(2));
        IllegalArgumentException osobni = assertThrows(IllegalArgumentException.class,
                () -> evidence.najdiOtevrenyTymovyUkol(3));

        assertEquals("Položka #2 není týmový úkol.", zkouska.getMessage());
        assertEquals("Položka #3 není týmový úkol.", osobni.getMessage());
    }

    @Test
    void najdiOtevrenyTymovyUkolUHotovehoUkoluHodiVyjimkuSeSkutecnymCislem() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        evidence.pridejTymovyUkol("Analýza", dnes, klara);
        evidence.oznacHotovou(3);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.najdiOtevrenyTymovyUkol(3));

        assertEquals("Úkol #3 je už hotový.", chyba.getMessage());
    }

    @Test
    void oznacHotovouNastaviStavAVratiStejnouPolozku() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska zkouska = evidence.pridejZkousku("Matematika", dnes);

        StudijniPolozka vracena = evidence.oznacHotovou(1);

        assertSame(zkouska, vracena);
        assertTrue(zkouska.isHotova());
    }

    @Test
    void oznacHotovouNeexistujiciCisloHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.oznacHotovou(1));
        assertEquals("Položka s tímto číslem neexistuje.", chyba.getMessage());
    }

    @Test
    void dvojiDokonceniHodiIllegalArgumentExceptionSeStejnouZpravou() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejOsobniUkol("Esej", dnes);
        evidence.oznacHotovou(1);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.oznacHotovou(1));

        assertEquals("Položka už je hotová.", chyba.getMessage());
        assertTrue(evidence.najdi(1).isHotova());
    }

    @Test
    void pridejPrispevekPridaPrispevekKUkoluAVratiHo() {
        EvidencePolozek evidence = new EvidencePolozek();
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes.plusDays(4), klara);

        Prispevek prispevek = evidence.pridejPrispevek(1, klara, dnes, "Připravila jsem osnovu prezentace.");

        assertSame(klara, prispevek.getAutor());
        assertEquals(dnes, prispevek.getDatum());
        assertEquals("Připravila jsem osnovu prezentace.", prispevek.getPopis());
        assertEquals(List.of(prispevek), ukol.getPrispevky());
    }

    @Test
    void pridejPrispevekOrizneMezeryVPopisu() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        Prispevek prispevek = evidence.pridejPrispevek(1, klara, dnes, "  Osnova.  ");

        assertEquals("Osnova.", prispevek.getPopis());
    }

    @Test
    void pridejPrispevekZachovaStavUkoluAJehoTermin() {
        EvidencePolozek evidence = new EvidencePolozek();
        LocalDate termin = dnes.plusDays(4);
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", termin, klara);

        evidence.pridejPrispevek(1, klara, dnes, "Osnova.");
        evidence.pridejPrispevek(1, klara, dnes, "Slidy.");

        assertFalse(ukol.isHotova());
        assertEquals(termin, ukol.getTermin());
        assertEquals(List.of(ukol), evidence.getOtevreneTymoveUkoly());
        assertEquals(2, ukol.getPrispevky().size());
    }

    @Test
    void pridejPrispevekKPolozceKteraNeniTymovyUkolHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejPrispevek(1, klara, dnes, "Osnova."));

        assertEquals("Položka #1 není týmový úkol.", chyba.getMessage());
    }

    @Test
    void pridejPrispevekKHotovemuUkoluHodiIllegalArgumentExceptionAPrispevekNepridaUkol() {
        EvidencePolozek evidence = new EvidencePolozek();
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        evidence.oznacHotovou(1);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejPrispevek(1, klara, dnes, "Osnova."));

        assertEquals("Úkol #1 je už hotový.", chyba.getMessage());
        assertTrue(ukol.getPrispevky().isEmpty());
    }

    @Test
    void pridejPrispevekKNeexistujicimuUkoluHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejPrispevek(5, klara, dnes, "Osnova."));

        assertEquals("Položka s tímto číslem neexistuje.", chyba.getMessage());
    }

    @Test
    void pridejPrispevekSPrazdnymPopisemAChybejicimiUdajiHodiVyjimkuAUkolZustaneBezPrispevku() {
        EvidencePolozek evidence = new EvidencePolozek();
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        IllegalArgumentException prazdnyPopis = assertThrows(IllegalArgumentException.class,
                () -> evidence.pridejPrispevek(1, klara, dnes, "   "));
        assertEquals("Popis je povinný.", prazdnyPopis.getMessage());
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejPrispevek(1, klara, dnes, null));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejPrispevek(1, null, dnes, "Osnova."));
        assertThrows(IllegalArgumentException.class, () -> evidence.pridejPrispevek(1, klara, null, "Osnova."));

        assertTrue(ukol.getPrispevky().isEmpty());
    }

    @Test
    void getOtevreneRadiPodleTerminuAPriShodePodleCisla() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska pozdejsi = evidence.pridejZkousku("Pozdější", dnes.plusDays(5));
        OsobniUkol prvniStejnyDen = evidence.pridejOsobniUkol("První", dnes.plusDays(2));
        Zkouska druhyStejnyDen = evidence.pridejZkousku("Druhý", dnes.plusDays(2));
        TymovyUkol nejdriv = evidence.pridejTymovyUkol("Nejdřív", dnes.minusDays(1), klara);

        assertEquals(List.of(nejdriv, prvniStejnyDen, druhyStejnyDen, pozdejsi), evidence.getOtevrene());
    }

    @Test
    void getOtevreneVynechaHotovePolozky() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Hotová", dnes);
        Zkouska otevrena = evidence.pridejZkousku("Otevřená", dnes);
        evidence.oznacHotovou(1);

        assertEquals(List.of(otevrena), evidence.getOtevrene());
    }

    @Test
    void getOtevreneVPrazdneEvidenciAPoDokonceniVsehoJePrazdne() {
        EvidencePolozek evidence = new EvidencePolozek();
        assertTrue(evidence.getOtevrene().isEmpty());

        evidence.pridejZkousku("Matematika", dnes);
        evidence.oznacHotovou(1);

        assertTrue(evidence.getOtevrene().isEmpty());
    }

    @Test
    void getHotoveRadiPodleTerminuAPriShodePodleCisla() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska pozdejsi = evidence.pridejZkousku("Pozdější", dnes.plusDays(5));
        OsobniUkol prvniStejnyDen = evidence.pridejOsobniUkol("První", dnes.plusDays(2));
        Zkouska druhyStejnyDen = evidence.pridejZkousku("Druhý", dnes.plusDays(2));
        TymovyUkol nejdriv = evidence.pridejTymovyUkol("Nejdřív", dnes.minusDays(1), klara);
        evidence.pridejOsobniUkol("Otevřená", dnes);
        evidence.oznacHotovou(3);
        evidence.oznacHotovou(1);
        evidence.oznacHotovou(4);
        evidence.oznacHotovou(2);

        assertEquals(List.of(nejdriv, prvniStejnyDen, druhyStejnyDen, pozdejsi), evidence.getHotove());
    }

    @Test
    void getHotoveJeNaZacatkuPrazdne() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);

        assertTrue(evidence.getHotove().isEmpty());
    }

    @Test
    void dokoncenaPolozkaZustaneVHistoriiSeSvymTerminemAPrispevky() {
        EvidencePolozek evidence = new EvidencePolozek();
        LocalDate termin = dnes.plusDays(4);
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", termin, klara);
        Prispevek prvni = evidence.pridejPrispevek(1, klara, dnes, "Osnova.");
        Prispevek druhy = evidence.pridejPrispevek(1, klara, dnes, "Slidy.");

        evidence.oznacHotovou(1);

        assertEquals(List.of(ukol), evidence.getHotove());
        assertTrue(evidence.getOtevrene().isEmpty());
        assertEquals(List.of(ukol), evidence.getVsechny());
        assertEquals(termin, ukol.getTermin());
        assertEquals(List.of(prvni, druhy), ukol.getPrispevky());
    }

    @Test
    void getOtevreneTymoveUkolyVraciJenOtevreneTymoveUkolyPodleTerminuACisla() {
        EvidencePolozek evidence = new EvidencePolozek();
        TymovyUkol pozdejsi = evidence.pridejTymovyUkol("Pozdější", dnes.plusDays(6), klara);
        evidence.pridejZkousku("Zkouška", dnes);
        evidence.pridejOsobniUkol("Osobní", dnes);
        TymovyUkol hotovy = evidence.pridejTymovyUkol("Hotový", dnes, klara);
        TymovyUkol prvniStejnyDen = evidence.pridejTymovyUkol("První", dnes.plusDays(2), klara);
        TymovyUkol druhyStejnyDen = evidence.pridejTymovyUkol("Druhý", dnes.plusDays(2), klara);
        evidence.oznacHotovou(hotovy.getCislo());

        assertEquals(List.of(prvniStejnyDen, druhyStejnyDen, pozdejsi), evidence.getOtevreneTymoveUkoly());
    }

    @Test
    void getOtevreneTymoveUkolyBezTymovychUkoluJePrazdne() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);

        assertTrue(evidence.getOtevreneTymoveUkoly().isEmpty());
    }

    @Test
    void prehledyNejdouMenit() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska otevrena = evidence.pridejZkousku("Otevřená", dnes);
        evidence.pridejZkousku("Hotová", dnes);
        evidence.oznacHotovou(2);
        TymovyUkol ukol = evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        assertThrows(UnsupportedOperationException.class, () -> evidence.getOtevrene().add(otevrena));
        assertThrows(UnsupportedOperationException.class, () -> evidence.getHotove().remove(0));
        assertThrows(UnsupportedOperationException.class, () -> evidence.getOtevreneTymoveUkoly().add(ukol));
    }

    @Test
    void clenOdpovednyZaOtevrenyTymovyUkolJeVyuzity() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        assertTrue(evidence.jeClenVyuzity(1));
    }

    @Test
    void clenOdpovednyZaHotovyTymovyUkolJeVyuzity() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        evidence.oznacHotovou(1);

        assertTrue(evidence.jeClenVyuzity(1));
    }

    @Test
    void autorPrispevkuJeVyuzityIKdyzZaUkolNeodpovida() {
        EvidencePolozek evidence = new EvidencePolozek();
        ClenTymu tomas = new ClenTymu(2, "Tomáš");
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        evidence.pridejPrispevek(1, tomas, dnes, "Podklady.");

        assertTrue(evidence.jeClenVyuzity(2));
    }

    @Test
    void autorPrispevkuHotovehoUkoluJeVyuzity() {
        EvidencePolozek evidence = new EvidencePolozek();
        ClenTymu eva = new ClenTymu(3, "Eva");
        evidence.pridejTymovyUkol("Analýza", dnes, klara);
        evidence.pridejPrispevek(1, eva, dnes, "Požadavky.");
        evidence.oznacHotovou(1);

        assertTrue(evidence.jeClenVyuzity(3));
    }

    @Test
    void clenBezUkoluAPrispevkuNeniVyuzity() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);
        evidence.pridejPrispevek(1, klara, dnes, "Osnova.");

        assertFalse(evidence.jeClenVyuzity(2));
        assertFalse(evidence.jeClenVyuzity(99));
    }

    @Test
    void vPrazdneEvidenciNeniNikdoVyuzity() {
        EvidencePolozek evidence = new EvidencePolozek();

        assertFalse(evidence.jeClenVyuzity(1));
    }

    @Test
    void zkouskaAOsobniUkolClenaNevyuzivaji() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);
        evidence.pridejOsobniUkol("Esej", dnes);

        assertFalse(evidence.jeClenVyuzity(1));
    }

    @Test
    void jeClenVyuzityPorovnavaPodleCislaClenaNePodleObjektu() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejTymovyUkol("Prezentace", dnes, klara);

        assertTrue(evidence.jeClenVyuzity(new ClenTymu(1, "Jiná instance").getCislo()));
    }

    @Test
    void obnovPridaPolozkuSJejimCislemAPosuneCitac() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska zkouska = new Zkouska(5, "Matematika", dnes);

        evidence.obnov(zkouska);

        assertSame(zkouska, evidence.najdi(5));
        assertEquals(List.of(zkouska), evidence.getVsechny());
        assertEquals(6, evidence.getDalsiCislo());
        assertEquals(6, evidence.pridejOsobniUkol("Esej", dnes).getCislo());
    }

    @Test
    void obnovPolozkySNizsimCislemCitacNezmensi() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.obnov(new Zkouska(5, "Matematika", dnes));

        evidence.obnov(new OsobniUkol(2, "Esej", dnes));

        assertEquals(6, evidence.getDalsiCislo());
    }

    @Test
    void obnovenePolozkyJsouSerazenePodleCislaAPriShodeTerminuPodleCisla() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska paty = new Zkouska(5, "Pátá", dnes);
        OsobniUkol treti = new OsobniUkol(3, "Třetí", dnes);
        TymovyUkol prvni = new TymovyUkol(1, "První", dnes.plusDays(1), klara);

        evidence.obnov(paty);
        evidence.obnov(treti);
        evidence.obnov(prvni);

        assertEquals(List.of(prvni, treti, paty), evidence.getVsechny());
        assertEquals(List.of(treti, paty, prvni), evidence.getOtevrene());
    }

    @Test
    void obnovHotovePolozkyJiZachovaVHistorii() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska hotova = new Zkouska(1, "Matematika", dnes);
        hotova.oznacJakoHotovou();

        evidence.obnov(hotova);

        assertEquals(List.of(hotova), evidence.getHotove());
        assertTrue(evidence.getOtevrene().isEmpty());
    }

    @Test
    void obnovTymovehoUkoluSPrispevkyZachovaVyuzitiClena() {
        EvidencePolozek evidence = new EvidencePolozek();
        ClenTymu eva = new ClenTymu(3, "Eva");
        TymovyUkol ukol = new TymovyUkol(6, "Analýza", dnes, klara);
        ukol.pridejPrispevek(new Prispevek(eva, dnes, "Požadavky."));

        evidence.obnov(ukol);

        assertTrue(evidence.jeClenVyuzity(1));
        assertTrue(evidence.jeClenVyuzity(3));
        assertSame(ukol, evidence.najdiOtevrenyTymovyUkol(6));
    }

    @Test
    void obnovNullHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.obnov(null));

        assertEquals("Položka je povinná.", chyba.getMessage());
        assertTrue(evidence.getVsechny().isEmpty());
    }

    @Test
    void obnovExistujiciCisloHodiVyjimkuANezmeniEvidenci() {
        EvidencePolozek evidence = new EvidencePolozek();
        Zkouska puvodni = new Zkouska(3, "Matematika", dnes);
        evidence.obnov(puvodni);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.obnov(new OsobniUkol(3, "Esej", dnes)));

        assertEquals("Položka #3 už existuje.", chyba.getMessage());
        assertEquals(List.of(puvodni), evidence.getVsechny());
        assertEquals(4, evidence.getDalsiCislo());
    }

    @Test
    void obnovCislaKteryUzPridelilaEvidenceHodiVyjimku() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.pridejZkousku("Matematika", dnes);

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.obnov(new Zkouska(1, "Jiná", dnes)));

        assertEquals("Položka #1 už existuje.", chyba.getMessage());
    }

    @Test
    void novaEvidenceMaDalsiCisloJedna() {
        EvidencePolozek evidence = new EvidencePolozek();

        assertEquals(1, evidence.getDalsiCislo());
    }

    @Test
    void dalsiCisloSeZvysujeUspesnymPridanimAChybouSeNemeni() {
        EvidencePolozek evidence = new EvidencePolozek();

        evidence.pridejZkousku("Matematika", dnes);
        assertEquals(2, evidence.getDalsiCislo());

        assertThrows(IllegalArgumentException.class, () -> evidence.pridejZkousku(" ", dnes));
        assertEquals(2, evidence.getDalsiCislo());
    }

    @Test
    void nastavDalsiCisloVPrazdneEvidenciOdmitneNulu() {
        EvidencePolozek evidence = new EvidencePolozek();

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.nastavDalsiCislo(0));

        assertEquals("Další číslo položky musí být alespoň 1.", chyba.getMessage());
        assertEquals(1, evidence.getDalsiCislo());
    }

    @Test
    void nastavDalsiCisloOdmitneHodnotuMensiNezNejvyssiCisloPlusJedna() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.obnov(new Zkouska(1, "Matematika", dnes));
        evidence.obnov(new OsobniUkol(3, "Esej", dnes));

        IllegalArgumentException chyba = assertThrows(IllegalArgumentException.class,
                () -> evidence.nastavDalsiCislo(3));

        assertEquals("Další číslo položky musí být alespoň 4.", chyba.getMessage());
        assertEquals(4, evidence.getDalsiCislo());
    }

    @Test
    void nastavDalsiCisloPrijmeMinimumAZachovaMezeruPoSmazanychCislech() {
        EvidencePolozek evidence = new EvidencePolozek();
        evidence.obnov(new Zkouska(1, "Matematika", dnes));
        evidence.obnov(new OsobniUkol(3, "Esej", dnes));

        evidence.nastavDalsiCislo(4);
        assertEquals(4, evidence.getDalsiCislo());

        evidence.nastavDalsiCislo(7);
        assertEquals(7, evidence.getDalsiCislo());
        assertEquals(7, evidence.pridejZkousku("Fyzika", dnes).getCislo());
    }
}
