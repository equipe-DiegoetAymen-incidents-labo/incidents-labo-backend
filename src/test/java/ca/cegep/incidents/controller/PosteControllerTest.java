package ca.cegep.incidents.controller;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.service.PosteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PosteControllerTest {

    @Mock
    private PosteService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PosteController(service))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void creer_sansLocalId_retourne400() throws Exception {
        mockMvc.perform(post("/api/postes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "numero": "Poste 12",
                            "etat": "FONCTIONNEL"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").isString());
    }

    @Test
    void changerEtat_etatInvalide_retourne400() throws Exception {
        mockMvc.perform(patch("/api/postes/1/etat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "etat": "ZZZ"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").isString());
    }
}