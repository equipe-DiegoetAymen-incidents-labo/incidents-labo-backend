package ca.cegep.incidents.controller;

import ca.cegep.incidents.exception.GestionnaireErreurs;
import ca.cegep.incidents.service.IncidentService;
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
class IncidentControllerTest {

    @Mock
    private IncidentService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new IncidentController(service))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void creer_sansPosteId_retourne400() throws Exception {
        mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "description": "Ecran noir",
                            "priorite": "HAUTE"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").isString());
    }

    @Test
    void modifier_sansPosteId_retourne400() throws Exception {
        mockMvc.perform(put("/api/incidents/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "description": "Ecran noir",
                            "priorite": "HAUTE"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").isString());
    }

    @Test
    void creer_prioriteInvalide_retourne400() throws Exception {
        mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "description": "Ecran noir",
                            "priorite": "ZZZ",
                            "posteId": 1
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").isString());
    }

    @Test
    void changerStatut_statutInvalide_retourne400() throws Exception {
        mockMvc.perform(patch("/api/incidents/1/statut")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "statut": "ZZZ"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreur").isString());
    }
}