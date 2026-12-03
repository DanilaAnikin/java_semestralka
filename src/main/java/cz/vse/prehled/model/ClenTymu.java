package cz.vse.prehled.model;

public class ClenTymu {

    private final int cislo;
    private final String jmeno;

    public ClenTymu(int cislo, String jmeno) {
        if (cislo <= 0) {
            throw new IllegalArgumentException("Číslo člena musí být kladné.");
        }
        if (jmeno == null || jmeno.isBlank()) {
            throw new IllegalArgumentException("Jméno je povinné.");
        }
        this.cislo = cislo;
        this.jmeno = jmeno;
    }

    public int getCislo() {
        return cislo;
    }

    public String getJmeno() {
        return jmeno;
    }

    @Override
    public String toString() {
        return "#" + cislo + " " + jmeno;
    }
}
