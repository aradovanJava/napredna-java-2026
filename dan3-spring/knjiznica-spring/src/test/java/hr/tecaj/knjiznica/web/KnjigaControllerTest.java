package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.config.RootConfig;
import hr.tecaj.knjiznica.config.WebConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testovi web sloja bez pokretanja servlet kontejnera (MockMvc).
 * Spring podiže kompletan kontekst (RootConfig + WebConfig) nad H2 bazom.
 */
@SpringJUnitWebConfig({RootConfig.class, WebConfig.class})
class KnjigaControllerTest {

    private MockMvc mvc;

    @BeforeEach
    void priprema(WebApplicationContext ctx) {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    }

    @Test
    void popisKnjigaVracaPogledSModelom() throws Exception {
        mvc.perform(get("/knjige"))
                .andExpect(status().isOk())
                .andExpect(view().name("knjige"))
                .andExpect(model().attribute("knjige", hasSize(greaterThanOrEqualTo(6))));
    }

    @Test
    void novaKnjigaZahtijevaPrijavu() throws Exception {
        mvc.perform(get("/knjige/nova"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/prijava?povratak=*"));
    }

    @Test
    void neispravnaFormaVracaGreske() throws Exception {
        mvc.perform(post("/knjige/nova").sessionAttr("korisnik", "admin")
                        .param("naslov", "").param("autor", "").param("godinaIzdanja", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("forma"))
                .andExpect(model().attributeHasFieldErrors("knjiga", "naslov", "autor", "godinaIzdanja"));
    }

    @Test
    void restVracaJson() throws Exception {
        mvc.perform(get("/api/knjige/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.autor").value("Miroslav Krleža"));
    }

    @Test
    void restNepostojecaKnjigaVraca404ProblemDetail() throws Exception {
        mvc.perform(get("/api/knjige/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Knjiga s ID-om 999 ne postoji"));
    }

    @Test
    void restValidacija() throws Exception {
        mvc.perform(post("/api/knjige").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naslov\":\"\",\"autor\":\"X\",\"godinaIzdanja\":1000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.naslov").exists());
    }
}
