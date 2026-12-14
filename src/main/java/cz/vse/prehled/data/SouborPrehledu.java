package cz.vse.prehled.data;

import cz.vse.prehled.logika.EvidenceClenu;
import cz.vse.prehled.logika.EvidencePolozek;
import cz.vse.prehled.logika.EvidenceTymu;
import cz.vse.prehled.logika.Terminy;
import cz.vse.prehled.model.ClenTymu;
import cz.vse.prehled.model.OsobniUkol;
import cz.vse.prehled.model.PracovniTym;
import cz.vse.prehled.model.Prispevek;
import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;
import cz.vse.prehled.model.Zkouska;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SouborPrehledu {

    private static final String HLAVICKA = "PREHLED;1";
    private static final String BOM = "﻿";
    private static final String CITAC_CLENU = "CLEN";
    private static final String CITAC_TYMU = "TYM";
    private static final String CITAC_POLOZEK = "POLOZKA";

    private final Path soubor;

    public SouborPrehledu(Path soubor) {
        if (soubor == null) {
            throw new IllegalArgumentException("Cesta k souboru je povinná.");
        }
        this.soubor = soubor;
    }

    public Path getSoubor() {
        return soubor;
    }

    public void uloz(EvidenceClenu clenove, EvidenceTymu tymy, EvidencePolozek polozky) throws IOException {
        List<String> radky = new ArrayList<>();
        radky.add(HLAVICKA);
        radky.add(zaznam("CITAC", CITAC_CLENU, String.valueOf(clenove.getDalsiCislo())));
        radky.add(zaznam("CITAC", CITAC_TYMU, String.valueOf(tymy.getDalsiPoradi())));
        radky.add(zaznam("CITAC", CITAC_POLOZEK, String.valueOf(polozky.getDalsiCislo())));
        clenove.getVsichni().stream()
                .map(clen -> zaznam("CLEN", String.valueOf(clen.getCislo()), clen.getJmeno()))
                .forEach(radky::add);
        tymy.getVsichni().stream()
                .map(SouborPrehledu::zaznamTymu)
                .forEach(radky::add);
        polozky.getVsechny().stream()
                .map(SouborPrehledu::zaznamPolozky)
                .forEach(radky::add);
        polozky.getVsechny().stream()
                .filter(TymovyUkol.class::isInstance)
                .map(TymovyUkol.class::cast)
                .flatMap(ukol -> ukol.getPrispevky().stream().map(prispevek -> zaznamPrispevku(ukol, prispevek)))
                .forEach(radky::add);
        zapisBezpecne(String.join("\n", radky) + "\n");
    }

    public boolean nacti(EvidenceClenu clenove, EvidenceTymu tymy, EvidencePolozek polozky) throws IOException {
        if (!clenove.getVsichni().isEmpty() || !tymy.getVsichni().isEmpty() || !polozky.getVsechny().isEmpty()) {
            throw new IllegalStateException("Data se načítají jen do prázdných evidencí.");
        }
        if (!Files.exists(soubor)) {
            return false;
        }
        String nazev = soubor.getFileName().toString();
        List<String> radky;
        try {
            radky = Files.readAllLines(soubor, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            throw new IOException(nazev + ": soubor není v kódování UTF-8.", e);
        }
        if (radky.isEmpty() || !bezBom(radky.get(0)).equals(HLAVICKA)) {
            throw new IOException(nazev + ", řádek 1: Soubor nezačíná hlavičkou " + HLAVICKA + ".");
        }
        Map<String, Integer> citace = new HashMap<>();
        List<StudijniPolozka> hotove = new ArrayList<>();
        for (int i = 1; i < radky.size(); i++) {
            String radek = radky.get(i);
            if (radek.isBlank()) {
                continue;
            }
            try {
                nactiZaznam(ZaznamTxt.rozloz(radek), clenove, tymy, polozky, citace, hotove);
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new IOException(nazev + ", řádek " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        hotove.forEach(StudijniPolozka::oznacJakoHotovou);
        try {
            if (citace.containsKey(CITAC_CLENU)) {
                clenove.nastavDalsiCislo(citace.get(CITAC_CLENU));
            }
            if (citace.containsKey(CITAC_TYMU)) {
                tymy.nastavDalsiPoradi(citace.get(CITAC_TYMU));
            }
            if (citace.containsKey(CITAC_POLOZEK)) {
                polozky.nastavDalsiCislo(citace.get(CITAC_POLOZEK));
            }
        } catch (IllegalArgumentException e) {
            throw new IOException(nazev + ": " + e.getMessage(), e);
        }
        return true;
    }

    private void zapisBezpecne(String obsah) throws IOException {
        Path slozka = soubor.toAbsolutePath().getParent();
        if (slozka != null) {
            Files.createDirectories(slozka);
        }
        Path docasny = soubor.resolveSibling(soubor.getFileName() + ".tmp");
        try {
            Files.writeString(docasny, obsah, StandardCharsets.UTF_8);
            try {
                Files.move(docasny, soubor, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(docasny, soubor, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(docasny);
        }
    }

    private static String zaznam(String... pole) {
        return ZaznamTxt.sloz(List.of(pole));
    }

    private static String zaznamTymu(PracovniTym tym) {
        String cisla = tym.getCislaClenu().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        return zaznam("TYM", tym.getKod(), tym.getCil(), cisla);
    }

    private static String zaznamPolozky(StudijniPolozka polozka) {
        List<String> pole = new ArrayList<>(List.of("POLOZKA", typPolozky(polozka), String.valueOf(polozka.getCislo()),
                polozka.getNazev(), Terminy.formatuj(polozka.getTermin()), polozka.isHotova() ? "HOTOVA" : "OTEVRENA"));
        if (polozka instanceof TymovyUkol ukol) {
            pole.add(String.valueOf(ukol.getOdpovedny().getCislo()));
        }
        return ZaznamTxt.sloz(pole);
    }

    private static String zaznamPrispevku(TymovyUkol ukol, Prispevek prispevek) {
        return zaznam("PRISPEVEK", String.valueOf(ukol.getCislo()), String.valueOf(prispevek.getAutor().getCislo()),
                Terminy.formatuj(prispevek.getDatum()), prispevek.getPopis());
    }

    private static String typPolozky(StudijniPolozka polozka) {
        if (polozka instanceof Zkouska) {
            return "ZKOUSKA";
        }
        if (polozka instanceof OsobniUkol) {
            return "OSOBNI_UKOL";
        }
        if (polozka instanceof TymovyUkol) {
            return "TYMOVY_UKOL";
        }
        throw new IllegalArgumentException("Neznámý typ položky " + polozka.getTyp() + ".");
    }

    private static void nactiZaznam(List<String> pole, EvidenceClenu clenove, EvidenceTymu tymy,
                                    EvidencePolozek polozky, Map<String, Integer> citace,
                                    List<StudijniPolozka> hotove) {
        switch (pole.get(0)) {
            case "CITAC" -> nactiCitac(pole, citace);
            case "CLEN" -> {
                pocetPoli(pole, 3);
                clenove.obnov(kladneCislo(pole.get(1), "číslo člena"), pole.get(2));
            }
            case "TYM" -> nactiTym(pole, clenove, tymy);
            case "POLOZKA" -> nactiPolozku(pole, clenove, polozky, hotove);
            case "PRISPEVEK" -> nactiPrispevek(pole, clenove, polozky);
            default -> throw new IllegalArgumentException("Neznámý typ záznamu " + pole.get(0) + ".");
        }
    }

    private static void nactiCitac(List<String> pole, Map<String, Integer> citace) {
        pocetPoli(pole, 3);
        String nazev = pole.get(1);
        if (!List.of(CITAC_CLENU, CITAC_TYMU, CITAC_POLOZEK).contains(nazev)) {
            throw new IllegalArgumentException("Neznámý čítač " + nazev + ".");
        }
        int hodnota = kladneCislo(pole.get(2), "hodnota čítače");
        if (citace.putIfAbsent(nazev, hodnota) != null) {
            throw new IllegalArgumentException("Čítač " + nazev + " je v souboru víckrát.");
        }
    }

    private static void nactiTym(List<String> pole, EvidenceClenu clenove, EvidenceTymu tymy) {
        pocetPoli(pole, 4);
        List<Integer> cislaClenu = pole.get(3).isEmpty() ? List.of() : Arrays.stream(pole.get(3).split(",", -1))
                .map(text -> kladneCislo(text, "číslo člena týmu"))
                .toList();
        cislaClenu.forEach(clenove::najdi);
        tymy.obnov(pole.get(1), pole.get(2), cislaClenu);
    }

    private static void nactiPolozku(List<String> pole, EvidenceClenu clenove, EvidencePolozek polozky,
                                     List<StudijniPolozka> hotove) {
        String typ = pole.size() > 1 ? pole.get(1) : "";
        pocetPoli(pole, typ.equals("TYMOVY_UKOL") ? 7 : 6);
        int cislo = kladneCislo(pole.get(2), "číslo položky");
        String nazev = pole.get(3);
        StudijniPolozka polozka = switch (typ) {
            case "ZKOUSKA" -> new Zkouska(cislo, nazev, Terminy.parsuj(pole.get(4)));
            case "OSOBNI_UKOL" -> new OsobniUkol(cislo, nazev, Terminy.parsuj(pole.get(4)));
            case "TYMOVY_UKOL" -> new TymovyUkol(cislo, nazev, Terminy.parsuj(pole.get(4)),
                    clenove.najdi(kladneCislo(pole.get(6), "číslo odpovědného člena")));
            default -> throw new IllegalArgumentException("Neznámý typ položky " + typ + ".");
        };
        boolean hotova = switch (pole.get(5)) {
            case "OTEVRENA" -> false;
            case "HOTOVA" -> true;
            default -> throw new IllegalArgumentException("Neznámý stav položky " + pole.get(5) + ".");
        };
        polozky.obnov(polozka);
        if (hotova) {
            hotove.add(polozka);
        }
    }

    private static void nactiPrispevek(List<String> pole, EvidenceClenu clenove, EvidencePolozek polozky) {
        pocetPoli(pole, 5);
        int cisloUkolu = kladneCislo(pole.get(1), "číslo úkolu");
        if (!(polozky.najdi(cisloUkolu) instanceof TymovyUkol ukol)) {
            throw new IllegalArgumentException("Položka #" + cisloUkolu + " není týmový úkol, příspěvek k ní nepatří.");
        }
        ClenTymu autor = clenove.najdi(kladneCislo(pole.get(2), "číslo autora"));
        ukol.pridejPrispevek(new Prispevek(autor, Terminy.parsuj(pole.get(3)), pole.get(4)));
    }

    private static void pocetPoli(List<String> pole, int ocekavany) {
        if (pole.size() != ocekavany) {
            throw new IllegalArgumentException("Záznam " + pole.get(0) + " má špatný počet polí: očekáváno "
                    + ocekavany + ", nalezeno " + pole.size() + ".");
        }
    }

    private static int kladneCislo(String text, String nazevPole) {
        int cislo;
        try {
            cislo = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            cislo = 0;
        }
        if (cislo <= 0) {
            throw new IllegalArgumentException("Pole „" + nazevPole + "“ musí být kladné celé číslo, je tam „"
                    + text + "“.");
        }
        return cislo;
    }

    private static String bezBom(String radek) {
        return radek.startsWith(BOM) ? radek.substring(BOM.length()) : radek;
    }
}
