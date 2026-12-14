package cz.vse.prehled.logika;

import cz.vse.prehled.model.StudijniPolozka;
import cz.vse.prehled.model.TymovyUkol;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class PrehledTerminu {
    private static final Comparator<StudijniPolozka> PODLE_TERMINU =
            Comparator.comparing(StudijniPolozka::getTermin).thenComparingInt(StudijniPolozka::getCislo);
    private static final String ODSAZENI_POLOZKY = "  ";
    private static final String ODSAZENI_POD_POLOZKOU = "     ";

    private PrehledTerminu() {
    }

    public static Map<Skupina, List<StudijniPolozka>> rozdelDoSkupin(List<StudijniPolozka> polozky, LocalDate dnes) {
        return polozky.stream()
                .filter(polozka -> !polozka.isHotova())
                .sorted(PODLE_TERMINU)
                .collect(Collectors.groupingBy(
                        polozka -> Terminy.zarad(polozka.getTermin(), dnes),
                        () -> new EnumMap<>(Skupina.class),
                        Collectors.toList()));
    }

    public static List<String> otevrenePolozky(List<StudijniPolozka> polozky, LocalDate dnes) {
        Map<Skupina, List<StudijniPolozka>> skupiny = rozdelDoSkupin(polozky, dnes);
        if (skupiny.isEmpty()) {
            return List.of("Žádné otevřené položky.");
        }
        List<String> radky = new ArrayList<>();
        skupiny.forEach((skupina, polozkySkupiny) -> {
            radky.add(skupina.getPopis());
            for (StudijniPolozka polozka : polozkySkupiny) {
                radky.add(ODSAZENI_POLOZKY + polozka);
                if (skupina == Skupina.TENTO_TYDEN && polozka instanceof TymovyUkol ukol) {
                    radky.add(ODSAZENI_POD_POLOZKOU + stavTymovehoUkolu(ukol));
                }
            }
        });
        return radky;
    }

    public static String stavTymovehoUkolu(TymovyUkol ukol) {
        String odpovida = "Odpovídá " + ukol.getOdpovedny().getJmeno();
        return ukol.getPosledniPrispevek()
                .map(prispevek -> odpovida + " | Poslední příspěvek " + Terminy.formatuj(prispevek.getDatum()))
                .orElse(odpovida + " | Zatím bez příspěvku");
    }

    public static List<String> historie(List<StudijniPolozka> polozky) {
        List<String> radky = polozky.stream()
                .filter(StudijniPolozka::isHotova)
                .sorted(PODLE_TERMINU)
                .flatMap(PrehledTerminu::radkyHistorie)
                .toList();
        if (radky.isEmpty()) {
            return List.of("Historie je prázdná.");
        }
        return radky;
    }

    public static List<String> detail(StudijniPolozka polozka) {
        String stav = polozka.isHotova() ? "Hotová" : "Otevřená";
        List<String> radky = new ArrayList<>();
        radky.add("#" + polozka.getCislo() + " " + polozka.getNazev() + " | " + stav
                + " | Termín " + Terminy.formatuj(polozka.getTermin()));
        if (polozka instanceof TymovyUkol ukol) {
            if (ukol.getPrispevky().isEmpty()) {
                radky.add("Zatím bez příspěvku");
            } else {
                ukol.getPrispevky().forEach(prispevek -> radky.add(prispevek.toString()));
            }
        }
        return radky;
    }

    private static Stream<String> radkyHistorie(StudijniPolozka polozka) {
        Stream<String> radekPolozky = Stream.of(ODSAZENI_POLOZKY + polozka);
        if (polozka instanceof TymovyUkol ukol) {
            Stream<String> radkyPrispevku = ukol.getPrispevky().stream()
                    .map(prispevek -> ODSAZENI_POD_POLOZKOU + prispevek);
            return Stream.concat(radekPolozky, radkyPrispevku);
        }
        return radekPolozky;
    }
}
