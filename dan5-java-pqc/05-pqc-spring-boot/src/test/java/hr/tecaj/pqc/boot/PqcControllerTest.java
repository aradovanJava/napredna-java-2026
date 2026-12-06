package hr.tecaj.pqc.boot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PqcControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void potpisIProvjera() throws Exception {
        String odgovor = mvc.perform(post("/api/pqc/potpisi").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tekst\":\"Pozdrav\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algoritam").value("ML-DSA-65"))
                .andReturn().getResponse().getContentAsString();

        mvc.perform(post("/api/pqc/provjeri").contentType(MediaType.APPLICATION_JSON).content(odgovor))
                .andExpect(jsonPath("$.ispravan").value(true));

        String izmijenjeno = JsonMapper.builder().build().readTree(odgovor).toString().replace("Pozdrav", "Pozdrav!");
        mvc.perform(post("/api/pqc/provjeri").contentType(MediaType.APPLICATION_JSON).content(izmijenjeno))
                .andExpect(jsonPath("$.ispravan").value(false));
    }

    @Test
    void javniKljucevi() throws Exception {
        mvc.perform(get("/api/pqc/javni-kljucevi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kemAlgoritam").value("ML-KEM-768"));
    }
}
