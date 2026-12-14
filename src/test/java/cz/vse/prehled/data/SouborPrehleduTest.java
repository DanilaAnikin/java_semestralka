package cz.vse.prehled.data;

import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.PracovniTym;
import cz.vse.prehled.model.Prispevek;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SouborPrehleduTest {

    private static final String OCEKAVANY_SOUBOR = String.join("\n",
            "PREHLED;1",
            "CITAC;CLEN;4",
            "CITAC;TYM;3",
            "CITAC;POLOZKA;5",
            "CLEN;1;Klára",
            "CLEN;2;Tomáš",
            "TYM;A;Web\\; prezentace;1,2",
            "TYM;B;Bez členů;",
            "POLOZKA;ZKOUSKA;1;Programování v Javě;10.12.2026;OTEVRENA",
            "POLOZKA;TYMOVY_UKOL;2;Prezentace;11.12.2026;OTEVRENA;1",
            "POLOZKA;OSOBNI_UKOL;3;Záloha do C:\\\\data;06.12.2026;HOTOVA",
            "POLOZKA;TYMOVY_UKOL;4;Analýza;04.12.2026;HOTOVA;2",
            "PRISPEVEK;2;2;05.12.2026;Osnova",
            "PRISPEVEK;2;1;07.12.2026;Hotovo\\; zbývá kontrola",
            "PRISPEVEK;4;2;03.12.2026;Požadavky sepsány") + "\n";

    @TempDir
    Path slozka;

    private Path soubor;
    private EvidenceClenu clenove;
    private EvidenceTymu tymy;
    private EvidencePolozek polozky;
    private EvidenceClenu noviClenove;
    private EvidenceTymu noveTymy;
    private EvidencePolozek novePolozky;

    @BeforeEach
    void pripravData() {
        soubor = slozka.resolve("prehled.txt");
        clenove = new EvidenceClenu();
        tymy = new EvidenceTymu();
        polozky = new EvidencePolozek();
        noviClenove = new EvidenceClenu();
        noveTymy = new EvidenceTymu();
        novePolozky = new EvidencePolozek();

        ClenTymu klara = clenove.pridej("Klára");
        ClenTymu tomas = clenove.pridej("Tomáš");
        clenove.pridej("Eva");
        clenove.odstran(3);
        tymy.vytvor("Web; prezentace");
        tymy.pridejClena("A", 2, clenove);
        tymy.pridejClena("A", 1, clenove);
        tymy.vytvor("Bez členů");
        polozky.pridejZkousku("Programování v Javě", LocalDate.of(2026, 12, 10));
        polozky.pridejTymovyUkol("Prezentace", LocalDate.of(2026, 12, 11), klara);
        polozky.pridejOsobniUkol("Záloha do C:\\data", LocalDate.of(2026, 12, 6));
        polozky.pridejTymovyUkol("Analýza", LocalDate.of(2026, 12, 4), tomas);
        polozky.pridejPrispevek(4, tomas, LocalDate.of(2026, 12, 3), "Požadavky sepsány");
        polozky.pridejPrispevek(2, tomas, LocalDate.of(2026, 12, 5), "Osnova");
        polozky.pridejPrispevek(2, klara, LocalDate.of(2026, 12, 7), "Hotovo; zbývá kontrola");
        polozky.oznacHotovou(3);
        polozky.oznacHotovou(4);
    }

    private boolean nactiZnovu() throws IOException {
        return new SouborPrehledu(soubor).nacti(noviClenove, noveTymy, novePolozky);
    }

    private IOException chybaNacteniSouboru(String obsah) throws IOException {
        Files.writeString(soubor, obsah, StandardCharsets.UTF_8);
        SouborPrehledu prehled = new SouborPrehledu(soubor);
        return assertThrows(IOException.class,
                () -> prehled.nacti(new EvidenceClenu(), new EvidenceTymu(), new EvidencePolozek()));
    }

    private String chybaNacteni(String obsah) throws IOException {
        IOException chyba = chybaNacteniSouboru(obsah);
        assertNotNull(chyba.getCause());
        return chyba.getMessage();
    }

    private void overChybuNaRadku(int radek, String obsah) throws IOException {
        String zprava = chybaNacteni(obsah);
        assertTrue(zprava.startsWith("prehled.txt, řádek " + radek + ": "), zprava);
    }

    @Test
    void ulozeniZapiseZaznamyVPoradiPodleFormatu() throws IOException {
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertEquals(OCEKAVANY_SOUBOR, Files.readString(soubor, StandardCharsets.UTF_8));
    }

    @Test
    void poUlozeniNezustaneDocasnySouborAStarySeNahradi() throws IOException {
        Files.writeString(soubor, "starý obsah", StandardCharsets.UTF_8);

        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertEquals(OCEKAVANY_SOUBOR, Files.readString(soubor, StandardCharsets.UTF_8));
        assertFalse(Files.exists(slozka.resolve("prehled.txt.tmp")));
    }

    @Test
    void ulozeniVytvoriChybejiciSlozku() throws IOException {
        soubor = slozka.resolve("data").resolve("prehled.txt");

        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertTrue(Files.exists(soubor));
    }

    @Test
    void kontrolaPoRestartuZachovaClenyTymyACitace() throws IOException {
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertTrue(nactiZnovu());

        assertEquals(List.of("#1 Klára", "#2 Tomáš"),
                noviClenove.getVsichni().stream().map(ClenTymu::toString).toList());
        assertEquals(List.of("A - Web; prezentace", "B - Bez členů"),
                noveTymy.getVsichni().stream().map(PracovniTym::toString).toList());
        assertEquals(List.of(1, 2), List.copyOf(noveTymy.najdi("A").getCislaClenu()));
        assertTrue(noveTymy.najdi("B").getCislaClenu().isEmpty());
        assertEquals(4, noviClenove.getDalsiCislo());
        assertEquals(3, noveTymy.getDalsiPoradi());
        assertEquals(5, novePolozky.getDalsiCislo());
        assertEquals(4, noviClenove.pridej("Nový").getCislo());
        assertEquals("C", noveTymy.vytvor("Další tým").getKod());
    }

    @Test
    void kontrolaPoRestartuZachovaPolozkyStavAPrispevky() throws IOException {
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertTrue(nactiZnovu());

        assertEquals(polozky.getVsechny().stream().map(StudijniPolozka::toString).toList(),
                novePolozky.getVsechny().stream().map(StudijniPolozka::toString).toList());
        assertEquals(List.of(false, false, true, true),
                novePolozky.getVsechny().stream().map(StudijniPolozka::isHotova).toList());
        assertEquals(List.of(4, 3), novePolozky.getHotove().stream().map(StudijniPolozka::getCislo).toList());
        TymovyUkol prezentace = novePolozky.najdiOtevrenyTymovyUkol(2);
        assertEquals(List.of("05.12.2026 | Tomáš | Osnova", "07.12.2026 | Klára | Hotovo; zbývá kontrola"),
                prezentace.getPrispevky().stream().map(Prispevek::toString).toList());
        TymovyUkol analyza = (TymovyUkol) novePolozky.najdi(4);
        assertEquals(List.of("03.12.2026 | Tomáš | Požadavky sepsány"),
                analyza.getPrispevky().stream().map(Prispevek::toString).toList());
        assertEquals("Záloha do C:\\data", novePolozky.najdi(3).getNazev());
    }

    @Test
    void vazbyPoRestartuVedouNaStejneObjektyClenu() throws IOException {
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertTrue(nactiZnovu());

        TymovyUkol prezentace = novePolozky.najdiOtevrenyTymovyUkol(2);
        TymovyUkol analyza = (TymovyUkol) novePolozky.najdi(4);
        assertSame(noviClenove.najdi(1), prezentace.getOdpovedny());
        assertSame(noviClenove.najdi(2), prezentace.getPrispevky().get(0).getAutor());
        assertSame(noviClenove.najdi(1), prezentace.getPrispevky().get(1).getAutor());
        assertSame(noviClenove.najdi(2), analyza.getOdpovedny());
        assertSame(noviClenove.najdi(2), analyza.getPrispevky().get(0).getAutor());
    }

    @Test
    void opakovaneUlozeniPoNacteniDaStejnySoubor() throws IOException {
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);
        assertTrue(nactiZnovu());
        Path kopie = slozka.resolve("kopie.txt");

        new SouborPrehledu(kopie).uloz(noviClenove, noveTymy, novePolozky);

        assertEquals(OCEKAVANY_SOUBOR, Files.readString(kopie, StandardCharsets.UTF_8));
    }

    @Test
    void tymBezClenuPrezijeRestart() throws IOException {
        EvidenceTymu jedenTym = new EvidenceTymu();
        jedenTym.vytvor("Zatím bez lidí");
        new SouborPrehledu(soubor).uloz(new EvidenceClenu(), jedenTym, new EvidencePolozek());

        assertTrue(nactiZnovu());

        assertEquals("A - Zatím bez lidí", noveTymy.najdi("A").toString());
        assertTrue(noveTymy.najdi("A").getCislaClenu().isEmpty());
    }

    @Test
    void konceRadkuWindowsSeNactou() throws IOException {
        Files.writeString(soubor, OCEKAVANY_SOUBOR.replace("\n", "\r\n"), StandardCharsets.UTF_8);

        assertTrue(nactiZnovu());

        assertEquals(4, novePolozky.getVsechny().size());
        assertEquals("Hotovo; zbývá kontrola",
                novePolozky.najdiOtevrenyTymovyUkol(2).getPrispevky().get(1).getPopis());
    }

    @Test
    void bomNaZacatkuSouboruSePreskoci() throws IOException {
        Files.writeString(soubor, "\uFEFFPREHLED;1\nCLEN;1;Klára\n", StandardCharsets.UTF_8);

        assertTrue(nactiZnovu());

        assertEquals("Klára", noviClenove.najdi(1).getJmeno());
    }

    @Test
    void prazdneRadkySePreskociAleCislujiSe() throws IOException {
        assertEquals("prehled.txt, řádek 4: Pole „číslo člena“ musí být kladné celé číslo, je tam „x“.",
                chybaNacteni("PREHLED;1\n\nCLEN;1;Klára\nCLEN;x;Eva\n"));
    }

    @Test
    void chybejiciSouborZnamenaPrazdnyPrehled() throws IOException {
        assertFalse(nactiZnovu());

        assertTrue(noviClenove.getVsichni().isEmpty());
        assertTrue(noveTymy.getVsichni().isEmpty());
        assertTrue(novePolozky.getVsechny().isEmpty());
        assertFalse(Files.exists(soubor));
    }

    @Test
    void nactiJenDoPrazdnychEvidenci() throws IOException {
        new SouborPrehledu(soubor).uloz(clenove, tymy, polozky);

        assertThrows(IllegalStateException.class, () -> new SouborPrehledu(soubor).nacti(clenove, tymy, polozky));
    }

    @Test
    void ukazkovaDataSeNactou() throws IOException {
        SouborPrehledu ukazka = new SouborPrehledu(Path.of("ukazka", "prehled.txt"));

        assertTrue(ukazka.nacti(noviClenove, noveTymy, novePolozky));

        assertEquals(3, noviClenove.getVsichni().size());
        assertEquals(2, noveTymy.getVsichni().size());
        assertEquals(6, novePolozky.getVsechny().size());
        assertEquals(List.of(1, 2), List.copyOf(noveTymy.najdi("A").getCislaClenu()));
        assertEquals(List.of(1, 3), List.copyOf(noveTymy.najdi("B").getCislaClenu()));
        assertEquals(5, noviClenove.getDalsiCislo());
        assertEquals(3, noveTymy.getDalsiPoradi());
        assertEquals(7, novePolozky.getDalsiCislo());
        assertEquals(List.of(5, 6), novePolozky.getHotove().stream().map(StudijniPolozka::getCislo).toList());
        TymovyUkol analyza = (TymovyUkol) novePolozky.najdi(6);
        assertEquals("03.12.2026 | Eva | Sepsala jsem požadavky; prošli jsme je spolu.",
                analyza.getPrispevky().get(0).toString());
        assertTrue(novePolozky.najdiOtevrenyTymovyUkol(2).getPrispevky().isEmpty());
    }

    @Test
    void ukazkovaDataJsouVeStejnemTvaruJakoUlozeni() throws IOException {
        Path ukazka = Path.of("ukazka", "prehled.txt");
        assertTrue(new SouborPrehledu(ukazka).nacti(noviClenove, noveTymy, novePolozky));

        new SouborPrehledu(soubor).uloz(noviClenove, noveTymy, novePolozky);

        assertEquals(Files.readString(ukazka, StandardCharsets.UTF_8), Files.readString(soubor, StandardCharsets.UTF_8));
    }

    @Test
    void spatnaHlavickaJeChybaNaPrvnimRadku() throws IOException {
        assertEquals("prehled.txt, řádek 1: Soubor nezačíná hlavičkou PREHLED;1.", chybaPrvnihoRadku("PREHLED;2\n"));
        assertEquals("prehled.txt, řádek 1: Soubor nezačíná hlavičkou PREHLED;1.", chybaPrvnihoRadku(""));
        assertEquals("prehled.txt, řádek 1: Soubor nezačíná hlavičkou PREHLED;1.",
                chybaPrvnihoRadku("CLEN;1;Klára\n"));
    }

    private String chybaPrvnihoRadku(String obsah) throws IOException {
        return chybaNacteniSouboru(obsah).getMessage();
    }

    @Test
    void neznamyTypZaznamuJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 2: Neznámý typ záznamu UKOL.", chybaNacteni("PREHLED;1\nUKOL;1;Klára\n"));
    }

    @Test
    void spatnyPocetPoliJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 2: Záznam CLEN má špatný počet polí: očekáváno 3, nalezeno 2.",
                chybaNacteni("PREHLED;1\nCLEN;1\n"));
        overChybuNaRadku(3, "PREHLED;1\nCLEN;1;Klára\nPOLOZKA;TYMOVY_UKOL;1;Prezentace;11.12.2026;OTEVRENA\n");
        overChybuNaRadku(2, "PREHLED;1\nTYM;A;Web\n");
        overChybuNaRadku(2, "PREHLED;1\nPRISPEVEK;1;1;07.12.2026\n");
    }

    @Test
    void neplatneCisloJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 2: Pole „číslo člena“ musí být kladné celé číslo, je tam „0“.",
                chybaNacteni("PREHLED;1\nCLEN;0;Klára\n"));
        overChybuNaRadku(3, "PREHLED;1\nCLEN;1;Klára\nTYM;A;Web;1,,2\n");
        overChybuNaRadku(3, "PREHLED;1\nCLEN;1;Klára\nTYM;A;Web;1,\n");
        overChybuNaRadku(2, "PREHLED;1\nPOLOZKA;ZKOUSKA;-1;Matematika;18.12.2026;OTEVRENA\n");
    }

    @Test
    void neplatneDatumJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 2: Neplatné datum, zadej ho ve tvaru DD.MM.RRRR.",
                chybaNacteni("PREHLED;1\nPOLOZKA;ZKOUSKA;1;Matematika;31.02.2026;OTEVRENA\n"));
    }

    @Test
    void neznamyTypStavNeboCitacJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 2: Neznámý typ položky PROJEKT.",
                chybaNacteni("PREHLED;1\nPOLOZKA;PROJEKT;1;Web;18.12.2026;OTEVRENA\n"));
        assertEquals("prehled.txt, řádek 2: Neznámý stav položky ROZPRACOVANA.",
                chybaNacteni("PREHLED;1\nPOLOZKA;ZKOUSKA;1;Matematika;18.12.2026;ROZPRACOVANA\n"));
        assertEquals("prehled.txt, řádek 2: Neznámý čítač UKOL.", chybaNacteni("PREHLED;1\nCITAC;UKOL;5\n"));
    }

    @Test
    void citacSmiBytJenJednouAKladny() throws IOException {
        assertEquals("prehled.txt, řádek 3: Čítač CLEN je v souboru víckrát.",
                chybaNacteni("PREHLED;1\nCITAC;CLEN;5\nCITAC;CLEN;6\n"));
        assertEquals("prehled.txt, řádek 2: Pole „hodnota čítače“ musí být kladné celé číslo, je tam „0“.",
                chybaNacteni("PREHLED;1\nCITAC;POLOZKA;0\n"));
    }

    @Test
    void prilisMalyCitacJeChybaBezCislaRadku() throws IOException {
        String zprava = chybaNacteni("PREHLED;1\nCITAC;CLEN;2\nCLEN;3;Eva\n");

        assertTrue(zprava.startsWith("prehled.txt: "), zprava);
        assertTrue(zprava.contains("4"), zprava);
    }

    @Test
    void chybejiciCitacNevadi() throws IOException {
        Files.writeString(soubor, "PREHLED;1\nCLEN;3;Eva\n", StandardCharsets.UTF_8);

        assertTrue(nactiZnovu());

        assertEquals(4, noviClenove.getDalsiCislo());
    }

    @Test
    void odkazNaNeexistujicihoClenaJeChyba() throws IOException {
        overChybuNaRadku(3, "PREHLED;1\nCLEN;1;Klára\nTYM;A;Web;1,9\n");
        overChybuNaRadku(2, "PREHLED;1\nPOLOZKA;TYMOVY_UKOL;1;Prezentace;11.12.2026;OTEVRENA;1\n");
        overChybuNaRadku(4, "PREHLED;1\nCLEN;1;Klára\nPOLOZKA;TYMOVY_UKOL;1;Prezentace;11.12.2026;OTEVRENA;1\n"
                + "PRISPEVEK;1;2;07.12.2026;Osnova\n");
    }

    @Test
    void odkazMusiMiritNaDriveNactenyZaznam() throws IOException {
        overChybuNaRadku(2, "PREHLED;1\nTYM;A;Web;1\nCLEN;1;Klára\n");
        overChybuNaRadku(3, "PREHLED;1\nCLEN;1;Klára\nPRISPEVEK;1;1;07.12.2026;Osnova\n"
                + "POLOZKA;TYMOVY_UKOL;1;Prezentace;11.12.2026;OTEVRENA;1\n");
    }

    @Test
    void prispevekKPolozceKteraNeniTymovyUkolJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 4: Položka #1 není týmový úkol, příspěvek k ní nepatří.",
                chybaNacteni("PREHLED;1\nCLEN;1;Klára\nPOLOZKA;ZKOUSKA;1;Matematika;18.12.2026;OTEVRENA\n"
                        + "PRISPEVEK;1;1;07.12.2026;Osnova\n"));
    }

    @Test
    void prispevekKHotovemuUkoluSeNactePredDokoncenim() throws IOException {
        Files.writeString(soubor, "PREHLED;1\nCLEN;1;Klára\nPOLOZKA;TYMOVY_UKOL;1;Prezentace;11.12.2026;HOTOVA;1\n"
                + "PRISPEVEK;1;1;07.12.2026;Osnova\n", StandardCharsets.UTF_8);

        assertTrue(nactiZnovu());

        TymovyUkol ukol = (TymovyUkol) novePolozky.najdi(1);
        assertTrue(ukol.isHotova());
        assertEquals(1, ukol.getPrispevky().size());
    }

    @Test
    void duplicitniZaznamJeChybaZModelu() throws IOException {
        overChybuNaRadku(3, "PREHLED;1\nCLEN;1;Klára\nCLEN;1;Eva\n");
        overChybuNaRadku(3, "PREHLED;1\nTYM;A;Web;\nTYM;A;Java;\n");
        overChybuNaRadku(3, "PREHLED;1\nPOLOZKA;ZKOUSKA;1;Matematika;18.12.2026;OTEVRENA\n"
                + "POLOZKA;OSOBNI_UKOL;1;Esej;01.12.2026;OTEVRENA\n");
        overChybuNaRadku(2, "PREHLED;1\nCLEN;1; \n");
    }

    @Test
    void chybnaEscapeSekvenceJeChyba() throws IOException {
        assertEquals("prehled.txt, řádek 2: Neplatná escape sekvence \\r.", chybaNacteni("PREHLED;1\nCLEN;1;Klá\\ra\n"));
        assertEquals("prehled.txt, řádek 2: Řádek končí zpětným lomítkem.", chybaNacteni("PREHLED;1\nCLEN;1;Klára\\\n"));
    }

    @Test
    void zpravaObsahujeJenNazevSouboruBezCesty() throws IOException {
        String zprava = chybaNacteni("PREHLED;1\nNECO\n");

        assertFalse(zprava.contains(slozka.toString()), zprava);
    }

    @Test
    void souborMimoUtf8JeChyba() throws IOException {
        Files.writeString(soubor, "PREHLED;1\nCLEN;1;Klára\n", Charset.forName("windows-1250"));

        IOException chyba = assertThrows(IOException.class, this::nactiZnovu);

        assertEquals("prehled.txt: soubor není v kódování UTF-8.", chyba.getMessage());
    }

    @Test
    void cestaJePovinna() {
        assertThrows(IllegalArgumentException.class, () -> new SouborPrehledu(null));
        assertEquals(soubor, new SouborPrehledu(soubor).getSoubor());
    }
}
