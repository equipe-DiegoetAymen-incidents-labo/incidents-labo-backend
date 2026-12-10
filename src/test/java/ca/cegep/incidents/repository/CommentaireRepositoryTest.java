package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.Commentaire;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Tests de CommentaireRepository (dépôt en mémoire, sans Mockito). */
class CommentaireRepositoryTest {

    private final CommentaireRepository repository = new CommentaireRepository();

    @Test
    void shouldAttribuerUnIdWhenCommentaireSauvegarde() {
        // Arrange
        Commentaire commentaire = new Commentaire(null, 1L, "Marie", "Écran remplacé", LocalDateTime.now());

        // Act
        Commentaire sauvegarde = repository.save(commentaire);

        // Assert
        assertNotNull(sauvegarde.getId());
    }

    @Test
    void shouldConserverLIdWhenCommentaireDejaIdentifie() {
        // Arrange
        Commentaire commentaire = new Commentaire(5L, 1L, "Marie", "Écran remplacé", LocalDateTime.now());

        // Act
        Commentaire sauvegarde = repository.save(commentaire);

        // Assert
        assertEquals(5L, sauvegarde.getId());
    }

    @Test
    void shouldRetournerSeulementLesCommentairesDeLIncidentWhenFindByIncidentId() {
        // Arrange
        repository.save(new Commentaire(null, 1L, "Marie", "Premier", LocalDateTime.now()));
        repository.save(new Commentaire(null, 2L, "Jean", "Autre incident", LocalDateTime.now()));
        repository.save(new Commentaire(null, 1L, "Marie", "Deuxième", LocalDateTime.now()));

        // Act
        List<Commentaire> resultats = repository.findByIncidentId(1L);

        // Assert
        assertEquals(2, resultats.size());
    }
}
