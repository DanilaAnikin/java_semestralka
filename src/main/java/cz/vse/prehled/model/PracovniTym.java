package cz.vse.prehled.model;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public class PracovniTym {

    private final String kod;
    private final String cil;
    private final Set<Integer> cislaClenu = new TreeSet<>();

    public PracovniTym(String kod, String cil) {
        if (kod == null || kod.isBlank()) {
            throw new IllegalArgumentException("Kód týmu je povinný.");
        }
        if (cil == null || cil.isBlank()) {
            throw new IllegalArgumentException("Cíl týmu je povinný.");
        }
        this.kod = kod.trim().toUpperCase();
        this.cil = cil.trim();
    }

    public String getKod() {
        return kod;
    }

    public String getCil() {
        return cil;
    }

    public Set<Integer> getCislaClenu() {
        return Collections.unmodifiableSet(cislaClenu);
    }

    public boolean obsahujeClena(int cisloClena) {
        return cislaClenu.contains(cisloClena);
    }

    public void pridejClena(int cisloClena) {
        if (cisloClena <= 0) {
            throw new IllegalArgumentException("Číslo člena musí být kladné.");
        }
        if (!cislaClenu.add(cisloClena)) {
            throw new IllegalArgumentException("Člen #" + cisloClena + " už v týmu " + kod + " je.");
        }
    }

    public void odeberClena(int cisloClena) {
        if (!cislaClenu.remove(cisloClena)) {
            throw new IllegalArgumentException("Člen #" + cisloClena + " v týmu " + kod + " není.");
        }
    }

    public void odeberClenaPokudJeVTymu(int cisloClena) {
        cislaClenu.remove(cisloClena);
    }

    @Override
    public String toString() {
        return kod + " - " + cil;
    }
}
