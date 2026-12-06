package hr.tecaj.knjiznica.model;

/**
 * Domenski model knjige. Klasična JavaBean klasa (getteri/setteri)
 * kako bi je JSP EL, a kasnije i Spring, mogli jednostavno koristiti.
 */
public class Knjiga {

    private Long id;
    private String naslov;
    private String autor;
    private Integer godinaIzdanja;
    private String isbn;

    public Knjiga() {
    }

    public Knjiga(Long id, String naslov, String autor, Integer godinaIzdanja, String isbn) {
        this.id = id;
        this.naslov = naslov;
        this.autor = autor;
        this.godinaIzdanja = godinaIzdanja;
        this.isbn = isbn;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNaslov() { return naslov; }
    public void setNaslov(String naslov) { this.naslov = naslov; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public Integer getGodinaIzdanja() { return godinaIzdanja; }
    public void setGodinaIzdanja(Integer godinaIzdanja) { this.godinaIzdanja = godinaIzdanja; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    @Override
    public String toString() {
        return "Knjiga{id=" + id + ", naslov='" + naslov + "', autor='" + autor + "'}";
    }
}
