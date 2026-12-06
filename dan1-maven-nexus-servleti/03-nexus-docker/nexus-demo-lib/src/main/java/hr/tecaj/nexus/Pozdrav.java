package hr.tecaj.nexus;

/** Klasa iz interne biblioteke objavljene u lokalni Nexus. */
public final class Pozdrav {

    private Pozdrav() {
    }

    public static String pozdravi(String ime) {
        return "Pozdrav, " + ime + "! Ova poruka dolazi iz biblioteke s lokalnog Nexusa.";
    }
}
