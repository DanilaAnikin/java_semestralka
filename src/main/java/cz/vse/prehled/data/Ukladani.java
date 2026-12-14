package cz.vse.prehled.data;

import java.io.IOException;
import java.io.PrintStream;

@FunctionalInterface
public interface Ukladani {

    void uloz() throws IOException;

    default boolean ulozAOznam(PrintStream out, String zprava) {
        try {
            uloz();
        } catch (IOException e) {
            out.println("Změnu se nepodařilo uložit: " + e.getMessage());
            return false;
        }
        out.println(zprava);
        return true;
    }
}
