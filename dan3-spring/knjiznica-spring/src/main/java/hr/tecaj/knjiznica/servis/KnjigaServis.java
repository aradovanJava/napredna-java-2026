package hr.tecaj.knjiznica.servis;

import hr.tecaj.knjiznica.model.Knjiga;
import hr.tecaj.knjiznica.repozitorij.KnjigaRepozitorij;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servisni sloj s deklarativnim transakcijama.
 * @Transactional: Spring oko metode stvara proxy koji otvara/potvrđuje/poništava transakciju (AOP).
 */
@Service
@Transactional(readOnly = true)
public class KnjigaServis {

    private final KnjigaRepozitorij repozitorij;

    public KnjigaServis(KnjigaRepozitorij repozitorij) {
        this.repozitorij = repozitorij;
    }

    public List<Knjiga> trazi(String pojam) {
        return pojam == null || pojam.isBlank() ? repozitorij.dohvatiSve() : repozitorij.trazi(pojam);
    }

    public Knjiga dohvati(long id) {
        return repozitorij.dohvati(id).orElseThrow(() -> new KnjigaNijePronadenaException(id));
    }

    @Transactional
    public Knjiga spremi(Knjiga knjiga) {
        return repozitorij.spremi(knjiga);
    }

    @Transactional
    public void obrisi(long id) {
        if (!repozitorij.obrisi(id)) {
            throw new KnjigaNijePronadenaException(id);
        }
    }
}
