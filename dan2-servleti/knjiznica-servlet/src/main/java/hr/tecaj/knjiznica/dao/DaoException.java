package hr.tecaj.knjiznica.dao;

/** Neprovjerena iznimka koja "omata" SQLException. */
public class DaoException extends RuntimeException {
    public DaoException(String poruka, Throwable uzrok) {
        super(poruka, uzrok);
    }
}
