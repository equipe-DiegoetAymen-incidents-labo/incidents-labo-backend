package ca.cegep.incidents.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests du modèle ChangementStatut (constructeurs, getters et setters). */
class ChangementStatutTest {

    @Test
    void shouldConserverLesValeursWhenConstruitAvecTousLesChamps() {
        // Arrange
        LocalDateTime date = LocalDateTime.of(2026, 12, 10, 9, 30);

        // Act
        ChangementStatut changement = new ChangementStatut(1L, 2L, Statut.OUVERT, Statut.ASSIGNE, date);

        // Assert
        assertEquals(1L, changement.getId());
        assertEquals(2L, changement.getIncidentId());
        assertEquals(Statut.OUVERT, changement.getAncienStatut());
        assertEquals(Statut.ASSIGNE, changement.getNouveauStatut());
        assertEquals(date, changement.getDate());
    }

    @Test
    void shouldModifierLesValeursWhenSettersAppeles() {
        // Arrange
        ChangementStatut changement = new ChangementStatut();
        LocalDateTime date = LocalDateTime.of(2026, 12, 10, 10, 0);

        // Act
        changement.setId(3L);
        changement.setIncidentId(4L);
        changement.setAncienStatut(Statut.EN_COURS);
        changement.setNouveauStatut(Statut.RESOLU);
        changement.setDate(date);

        // Assert
        assertEquals(3L, changement.getId());
        assertEquals(4L, changement.getIncidentId());
        assertEquals(Statut.EN_COURS, changement.getAncienStatut());
        assertEquals(Statut.RESOLU, changement.getNouveauStatut());
        assertEquals(date, changement.getDate());
    }
}
