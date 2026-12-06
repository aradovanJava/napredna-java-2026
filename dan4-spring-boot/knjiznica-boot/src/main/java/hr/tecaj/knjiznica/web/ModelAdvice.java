package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.config.KnjiznicaSvojstva;
import org.springframework.boot.SpringBootVersion;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Atributi dostupni u svim predlošcima. */
@ControllerAdvice(basePackages = "hr.tecaj.knjiznica.web")
public class ModelAdvice {

    private final KnjiznicaSvojstva svojstva;

    public ModelAdvice(KnjiznicaSvojstva svojstva) {
        this.svojstva = svojstva;
    }

    @ModelAttribute("svojstva")
    public KnjiznicaSvojstva svojstva() {
        return svojstva;
    }

    @ModelAttribute("bootVerzija")
    public String bootVerzija() {
        return SpringBootVersion.getVersion();
    }
}
