package hr.tecaj.knjiznica.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * JPA entitet: Hibernate preslikava objekt na tablicu "knjiga" – SQL za CRUD više ne pišemo sami.
 */
@Entity
@Table(name = "knjiga")
public class Knjiga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Naslov je obavezan")
    @Size(max = 200, message = "Naslov smije imati najviše 200 znakova")
    private String naslov;

    @NotBlank(message = "Autor je obavezan")
    private String autor;

    @NotNull(message = "Godina izdanja je obavezna")
    @Min(value = 1450, message = "Godina mora biti barem 1450")
    @Max(value = 2100, message = "Godina nije ispravna")
    @Column(name = "godina_izdanja")
    private Integer godinaIzdanja;

    @Pattern(regexp = "^$|\\d{10}|\\d{13}", message = "ISBN mora imati 10 ili 13 znamenki")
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
}
