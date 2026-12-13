package pl.projekt.biblioteka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class KsiazkaControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listaKsiazekNieJestPusta() throws Exception {
        mvc.perform(get("/api/ksiazki"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tytul").exists());
    }

    @Test
    void dodanieKsiazki() throws Exception {
        mvc.perform(post("/api/ksiazki")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tytul\":\"Wiedzmin\",\"autor\":\"Andrzej Sapkowski\",\"rokWydania\":1990}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void ksiazkaBezTytuluToBlad() throws Exception {
        mvc.perform(post("/api/ksiazki")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"ktos\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nieMoznaWypozyczycDwaRazy() throws Exception {
        mvc.perform(put("/api/ksiazki/1/wypozycz")).andExpect(status().isOk());
        mvc.perform(put("/api/ksiazki/1/wypozycz")).andExpect(status().isConflict());
        mvc.perform(put("/api/ksiazki/1/zwroc")).andExpect(status().isOk());
    }

    @Test
    void healthDziala() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
