package hr.tecaj.knjiznica.servis;

import hr.tecaj.knjiznica.model.Knjiga;
import hr.tecaj.knjiznica.repozitorij.KnjigaRepozitorij;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class KnjigaServis {

    private final KnjigaRepozitorij repozitorij;

    public KnjigaServis(KnjigaRepozitorij repozitorij) {
        this.repozitorij = repozitorij;
    }

    public List<Knjiga> trazi(String pojam) {
        if (pojam == null || pojam.isBlank()) {
            return repozitorij.findAll(Sort.by("naslov"));
        }
        return repozitorij.findByNaslovContainingIgnoreCaseOrAutorContainingIgnoreCaseOrderByNaslov(pojam, pojam);
    }

    public Knjiga dohvati(long id) {
        return repozitorij.findById(id).orElseThrow(() -> new KnjigaNijePronadenaException(id));
    }

    @Transactional
    public Knjiga spremi(Knjiga knjiga) {
        return repozitorij.save(knjiga);
    }

    @Transactional
    public void obrisi(long id) {
        if (!repozitorij.existsById(id)) {
            throw new KnjigaNijePronadenaException(id);
        }
        repozitorij.deleteById(id);
    }
}
