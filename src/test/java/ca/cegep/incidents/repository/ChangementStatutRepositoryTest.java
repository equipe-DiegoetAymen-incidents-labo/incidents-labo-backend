package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.model.Statut;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Tests de ChangementStatutRepository (dépôt en mémoire, sans Mockito). */
class ChangementStatutRepositoryTest {

    private final ChangementStatutRepository repository = new ChangementStatutRepository();

    @Test
    void shouldAttribuerUnIdWhenChangementSauvegarde() {
        // Arrange
        ChangementStatut changement = new ChangementStatut(null, 1L, Statut.OUVERT, Statut.ASSIGNE,
                LocalDateTime.now());

        // Act
        ChangementStatut sauvegarde = repository.save(changement);

        // Assert
        assertNotNull(sauvegarde.getId());
    }

    @Test
    void shouldRetournerSeulementLesChangementsDeLIncidentWhenFindByIncidentId() {
        // Arrange
        repository.save(new ChangementStatut(null, 1L, Statut.OUVERT, Statut.ASSIGNE, LocalDateTime.now()));
        repository.save(new ChangementStatut(null, 2L, Statut.OUVERT, Statut.EN_COURS, LocalDateTime.now()));
        repository.save(new ChangementStatut(null, 1L, Statut.ASSIGNE, Statut.RESOLU, LocalDateTime.now()));

        // Act
        List<ChangementStatut> resultats = repository.findByIncidentId(1L);

        // Assert
        assertEquals(2, resultats.size());
        assertEquals(Statut.ASSIGNE, resultats.get(0).getNouveauStatut());
        assertEquals(Statut.RESOLU, resultats.get(1).getNouveauStatut());
    }
}
