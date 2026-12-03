package cz.vse.prehled.logika;

public enum Skupina {
    PO_TERMINU("Po termínu"),
    TENTO_TYDEN("Dnes a dalších 7 dní"),
    POZDEJI("Později");

    private final String popis;

    Skupina(String popis) {
        this.popis = popis;
    }

    public String getPopis() {
        return popis;
    }
}
