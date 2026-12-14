package cz.vse.prehled.logika;

import cz.vse.prehled.model.StudijniPolozka;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class PrehledTerminu {
    private static final Comparator<StudijniPolozka> PODLE_TERMINU =
            Comparator.comparing(StudijniPolozka::getTermin).thenComparingInt(StudijniPolozka::getCislo);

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
}
