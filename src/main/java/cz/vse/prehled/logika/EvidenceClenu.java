package cz.vse.prehled.logika;

import cz.vse.prehled.model.ClenTymu;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EvidenceClenu {

    private final Map<Integer, ClenTymu> clenove = new HashMap<>();
    private int dalsiCislo = 1;

    public ClenTymu pridej(String jmeno) {
        String upraveneJmeno = jmeno == null ? null : jmeno.trim();
        ClenTymu clen = new ClenTymu(dalsiCislo, upraveneJmeno);
        clenove.put(clen.getCislo(), clen);
        dalsiCislo++;
        return clen;
    }

    public List<ClenTymu> getVsichni() {
        return clenove.values().stream()
                .sorted(Comparator.comparingInt(ClenTymu::getCislo))
                .toList();
    }

    public ClenTymu najdi(int cislo) {
        ClenTymu clen = clenove.get(cislo);
        if (clen == null) {
            throw new IllegalArgumentException("Člen s tímto číslem neexistuje.");
        }
        return clen;
    }

    public ClenTymu odstran(int cislo) {
        ClenTymu odstraneny = clenove.remove(cislo);
        if (odstraneny == null) {
            throw new IllegalArgumentException("Člen s tímto číslem neexistuje.");
        }
        return odstraneny;
    }

    public ClenTymu obnov(int cislo, String jmeno) {
        if (clenove.containsKey(cislo)) {
            throw new IllegalArgumentException("Člen #" + cislo + " už existuje.");
        }
        String upraveneJmeno = jmeno == null ? null : jmeno.trim();
        ClenTymu clen = new ClenTymu(cislo, upraveneJmeno);
        clenove.put(cislo, clen);
        dalsiCislo = Math.max(dalsiCislo, cislo + 1);
        return clen;
    }

    public int getDalsiCislo() {
        return dalsiCislo;
    }

    public void nastavDalsiCislo(int dalsiCislo) {
        int minimum = clenove.keySet().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1;
        if (dalsiCislo < minimum) {
            throw new IllegalArgumentException("Další číslo člena musí být alespoň " + minimum + ".");
        }
        this.dalsiCislo = dalsiCislo;
    }
}
