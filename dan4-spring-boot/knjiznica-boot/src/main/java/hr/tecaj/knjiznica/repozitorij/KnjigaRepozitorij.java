package hr.tecaj.knjiznica.repozitorij;

import hr.tecaj.knjiznica.model.Knjiga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Spring Data JPA: implementaciju sučelja generira Spring u vrijeme izvođenja.
 * findAll, findById, save, deleteById... dobivamo "besplatno".
 */
public interface KnjigaRepozitorij extends JpaRepository<Knjiga, Long> {

    /** Upit izveden iz naziva metode. */
    List<Knjiga> findByNaslovContainingIgnoreCaseOrAutorContainingIgnoreCaseOrderByNaslov(String naslov, String autor);

    /** Ili eksplicitni JPQL upit. */
    @Query("select k from Knjiga k where k.godinaIzdanja < :godina order by k.godinaIzdanja")
    List<Knjiga> starijeOd(int godina);
}
