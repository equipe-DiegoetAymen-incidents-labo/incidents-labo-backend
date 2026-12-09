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
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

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

    @Test
    void lister_sansFiltre_retourneTousLesIncidents() throws Exception {
        Incident incident = new Incident(1L, "Ecran noir", Priorite.HAUTE,
                Statut.OUVERT, 1L, LocalDateTime.now(), null);

        when(service.filtrer(null, null, null, null, null))
                .thenReturn(List.of(incident));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void lister_avecFiltres_retourne200() throws Exception {
        mockMvc.perform(get("/api/incidents")
                .param("localId", "1")
                .param("priorite", "HAUTE")
                .param("statut", "OUVERT")
                .param("du", "2026-12-01")
                .param("au", "2026-12-08"))
                .andExpect(status().isOk());

        verify(service).filtrer(1L, Priorite.HAUTE, Statut.OUVERT,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 8));
    }

    @Test
    void exporterCsv_avecFiltre_retourne200() throws Exception {
        String csv = "id,description,priorite\n1,Ecran noir,HAUTE\n";

        when(service.exporterCsv(null, Priorite.HAUTE, null, null, null))
                .thenReturn(csv);

        mockMvc.perform(get("/api/incidents/export")
                .param("priorite", "HAUTE"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv;charset=UTF-8"))
                .andExpect(content().string(csv));
    }
}