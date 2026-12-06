package hr.tecaj.knjiznica;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Integracijski testovi cijele aplikacije (bez pokretanja pravog Tomcata). */
@SpringBootTest
@AutoConfigureMockMvc
class KnjiznicaApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void popisJeJavnoDostupan() throws Exception {
        mvc.perform(get("/knjige"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Seljačka buna")));
    }

    @Test
    void novaKnjigaTraziPrijavu() throws Exception {
        // preglednik šalje Accept: text/html -> preusmjeravanje na formu za prijavu
        // (REST klijent bez tog zaglavlja dobio bi 401 i WWW-Authenticate: Basic)
        mvc.perform(get("/knjige/nova").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/prijava"));
    }

    @Test
    @WithMockUser(username = "polaznik", roles = "USER")
    void prijavljeniKorisnikSpremaKnjigu() throws Exception {
        mvc.perform(post("/knjige/nova").with(csrf())
                        .param("naslov", "Kiklop").param("autor", "Ranko Marinković")
                        .param("godinaIzdanja", "1965").param("isbn", ""))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "USER")
    void obicniKorisnikNeMozeBrisati() throws Exception {
        mvc.perform(post("/knjige/1/obrisi").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void restApiSBasicAutentikacijom() throws Exception {
        mvc.perform(post("/api/knjige").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naslov\":\"Kiklop\",\"autor\":\"Ranko Marinković\",\"godinaIzdanja\":1965}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void actuatorHealth() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
