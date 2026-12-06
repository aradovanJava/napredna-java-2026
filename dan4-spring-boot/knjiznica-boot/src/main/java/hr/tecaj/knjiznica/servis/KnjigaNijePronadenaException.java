package hr.tecaj.knjiznica.servis;

public class KnjigaNijePronadenaException extends RuntimeException {
    public KnjigaNijePronadenaException(long id) {
        super("Knjiga s ID-om " + id + " ne postoji");
    }
}
