package cz.vse.prehled.data;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

final class ZaznamTxt {

    private static final char ODDELOVAC = ';';
    private static final char ESCAPE = '\\';

    private ZaznamTxt() {
    }

    static String sloz(List<String> pole) {
        if (pole == null || pole.isEmpty()) {
            throw new IllegalArgumentException("Záznam musí mít aspoň jedno pole.");
        }
        return pole.stream()
                .map(ZaznamTxt::escapuj)
                .collect(Collectors.joining(String.valueOf(ODDELOVAC)));
    }

    static List<String> rozloz(String radek) {
        if (radek == null) {
            throw new IllegalArgumentException("Řádek je povinný.");
        }
        List<String> pole = new ArrayList<>();
        StringBuilder hodnota = new StringBuilder();
        for (int i = 0; i < radek.length(); i++) {
            char znak = radek.charAt(i);
            if (znak == ODDELOVAC) {
                pole.add(hodnota.toString());
                hodnota.setLength(0);
            } else if (znak == ESCAPE) {
                i++;
                if (i == radek.length()) {
                    throw new IllegalArgumentException("Řádek končí zpětným lomítkem.");
                }
                char dalsi = radek.charAt(i);
                if (dalsi != ODDELOVAC && dalsi != ESCAPE) {
                    throw new IllegalArgumentException("Neplatná escape sekvence \\" + dalsi + ".");
                }
                hodnota.append(dalsi);
            } else {
                hodnota.append(znak);
            }
        }
        pole.add(hodnota.toString());
        return List.copyOf(pole);
    }

    private static String escapuj(String hodnota) {
        if (hodnota == null) {
            throw new IllegalArgumentException("Hodnota v záznamu je povinná.");
        }
        if (hodnota.indexOf('\n') >= 0 || hodnota.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("Hodnota v záznamu nesmí obsahovat konec řádku.");
        }
        return hodnota.replace("\\", "\\\\").replace(";", "\\;");
    }
}
