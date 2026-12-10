package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.model.Poste;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.model.EtatPoste;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.time.LocalDate;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.repository.CommentaireRepository;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.repository.ChangementStatutRepository;
import org.mockito.ArgumentCaptor;


/**
 * Tests de IncidentService.
 * Nommage : should<Résultat>When<Scénario>, structure Arrange / Act / Assert.
 */
@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Mock
    private PosteRepository posteRepository;

    @Mock
    private CommentaireRepository commentaireRepository;

    // Mockito crée le service et lui injecte les mocks déclarés ci-dessus.
    @InjectMocks
    private IncidentService service;

    @Mock
    private ChangementStatutRepository changementStatutRepository;

    // ---------- Les 3 squelettes de l'énoncé ----------

    @Test
    void calculerDelaiCibleHeures_prioriteHaute_estPlafonneA4Heures() {
        // Arrange : 10 h écoulées x 2 = 20 h, au-dessus du plafond de 4 h

        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.HAUTE, 10);

        // Assert
        assertEquals(4, delai);
    }

    @Test
    void changerStatut_incidentDejaFerme_lanceIllegalStateException() {
        // Arrange
        Incident incident = incidentAvecStatut(Statut.FERME);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> service.changerStatut(1L, Statut.EN_COURS));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_incidentValide_estSauvegardeParLeRepository() {
        // Arrange : le poste 1 existe, et le mock retourne l'incident reçu
        when(posteRepository.findById(1L))
            .thenReturn(Optional.of(new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L)));  
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Incident resultat = service.creer("Ecran noir", Priorite.HAUTE, 1L, null);

        // Assert
        assertEquals(Statut.OUVERT, resultat.getStatut());
        verify(repository).save(any(Incident.class));
    }

    @Test
    void shouldLancerRessourceIntrouvableWhenPosteInexistantALaCreation() {
        // Arrange
        when(posteRepository.findById(999L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class,
                () -> service.creer("Ecran noir", Priorite.HAUTE, 999L, null));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldLancerRessourceIntrouvableWhenPosteInexistantALaModification() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(incidentAvecStatut(Statut.OUVERT)));
        when(posteRepository.findById(999L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class,
                () -> service.modifier(1L, "Ecran noir", Priorite.HAUTE, 999L, null));
        verify(repository, never()).save(any());
    }

    // ---------- Tests de caractérisation : calculerDelaiCibleHeures ----------

    @Test
    void shouldRetourner2WhenPrioriteHauteEtUneHeureEcoulee() {
        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.HAUTE, 1);

        // Assert
        assertEquals(2, delai);
    }

    @Test
    void shouldRetourner10WhenPrioriteMoyenneEtDixHeuresEcoulees() {
        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.MOYENNE, 10);

        // Assert
        assertEquals(10, delai);
    }

    @Test
    void shouldRetourner24WhenPrioriteMoyenneDepasseLePlafond() {
        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.MOYENNE, 30);

        // Assert
        assertEquals(24, delai);
    }

    @Test
    void shouldRetourner5WhenPrioriteBasseEtDixHeuresEcoulees() {
        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.BASSE, 10);

        // Assert
        assertEquals(5, delai);
    }

    @Test
    void shouldRetourner72WhenPrioriteBasseDepasseLePlafond() {
        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.BASSE, 200);

        // Assert
        assertEquals(72, delai);
    }

    @Test
    void shouldRetourner0WhenAucuneHeureEcoulee() {
        // Act
        int delai = service.calculerDelaiCibleHeures(Priorite.HAUTE, 0);

        // Assert
        assertEquals(0, delai);
    }

    // ---------- Tests de caractérisation : assignerTechnicien et trouver ----------

    @Test
    void shouldPasserAAssigneWhenIncidentOuvert() {
        // Arrange
        Incident incident = incidentAvecStatut(Statut.OUVERT);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Incident resultat = service.assignerTechnicien(1L, "marie");

        // Assert
        assertEquals(Statut.ASSIGNE, resultat.getStatut());
    }

    @Test
    void shouldGarderEnCoursWhenIncidentDejaEnCours() {
        // Arrange
        Incident incident = incidentAvecStatut(Statut.EN_COURS);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Incident resultat = service.assignerTechnicien(1L, "marie");

        // Assert
        assertEquals(Statut.EN_COURS, resultat.getStatut());
    }    
    
    @Test
    void shouldLancerIllegalStateExceptionWhenAssignationSurIncidentResolu() {
        // Arrange
        Incident incident = incidentAvecStatut(Statut.RESOLU);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> service.assignerTechnicien(1L, "marie"));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldLancerIllegalStateExceptionWhenAssignationSurIncidentFerme() {
        // Arrange
        Incident incident = incidentAvecStatut(Statut.FERME);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> service.assignerTechnicien(1L, "marie"));
        verify(repository, never()).save(any());
    }


    @Test
    void shouldMettreLeNomEnFormeWhenTechnicienAssigne() {
        // Arrange : espaces autour et casse mélangée
        Incident incident = incidentAvecStatut(Statut.OUVERT);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Incident resultat = service.assignerTechnicien(1L, "  jOHN  ");

        // Assert
        assertEquals("John", resultat.getTechnicienAssigne());
    }

    @Test
    void shouldLancerIllegalArgumentExceptionWhenNomTechnicienVide() {
        // Arrange
        Incident incident = incidentAvecStatut(Statut.OUVERT);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> service.assignerTechnicien(1L, "   "));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldLancerRessourceIntrouvableWhenIncidentInexistant() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.trouver(99L));
    }

    @Test
    void shouldAjouterCommentaireWhenIncidentExiste() {
        // Arrange
        when(repository.findById(1L))
                .thenReturn(Optional.of(incidentAvecStatut(Statut.OUVERT)));
        when(commentaireRepository.save(any(Commentaire.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Commentaire resultat = service.ajouterCommentaire(1L, "Marie", "Cable remplace");

        // Assert
        assertEquals(1L, resultat.getIncidentId());
        assertEquals("Marie", resultat.getAuteur());
        assertEquals("Cable remplace", resultat.getTexte());
        assertNotNull(resultat.getDate());
        verify(commentaireRepository).save(any(Commentaire.class));
    }

    @Test
    void shouldListerCommentairesWhenIncidentExiste() {
        // Arrange
        when(repository.findById(1L))
                .thenReturn(Optional.of(incidentAvecStatut(Statut.OUVERT)));

        Commentaire commentaire = new Commentaire(1L, 1L, "Marie",
                "Cable remplace", LocalDateTime.now());

        when(commentaireRepository.findByIncidentId(1L))
                .thenReturn(List.of(commentaire));

        // Act
        List<Commentaire> resultat = service.listerCommentaires(1L);

        // Assert
        assertEquals(1, resultat.size());
        assertEquals("Cable remplace", resultat.get(0).getTexte());
    }

    @Test
    void shouldLancerIllegalArgumentExceptionWhenTexteVide() {
        // Arrange
        when(repository.findById(1L))
                .thenReturn(Optional.of(incidentAvecStatut(Statut.OUVERT)));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.ajouterCommentaire(1L, "Marie", "   "));

        verify(commentaireRepository, never()).save(any());
    }

    @Test
    void shouldLancerRessourceIntrouvableWhenCommentaireSurIncidentInexistant() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class,
                () -> service.ajouterCommentaire(99L, "Marie", "Cable remplace"));

        verify(commentaireRepository, never()).save(any());
      }
    // ---------- Tests de filtrage des incidents ----------

    @Test
    void shouldRetournerTousLesIncidentsWhenAucunFiltre() {
        // Arrange
        Incident incident1 = incidentAvecStatut(Statut.OUVERT);
        Incident incident2 = incidentAvecStatut(Statut.FERME);

        when(repository.findAll()).thenReturn(List.of(incident1, incident2));

        // Act
        List<Incident> resultats = service.filtrer(null, null, null, null, null);

        // Assert
        assertEquals(List.of(incident1, incident2), resultats);
    }

    @Test
    void shouldFiltrerLesIncidentsWhenLocalDemande() {
        // Arrange
        Incident incident1 = new Incident(1L, "Ecran noir", Priorite.HAUTE,
                Statut.OUVERT, 1L, LocalDateTime.now(), null);

        Incident incident2 = new Incident(2L, "Souris", Priorite.BASSE,
                Statut.OUVERT, 2L, LocalDateTime.now(), null);

        when(repository.findAll()).thenReturn(List.of(incident1, incident2));

        when(posteRepository.findById(1L))
                .thenReturn(Optional.of(new Poste(1L, "Poste 1", EtatPoste.FONCTIONNEL, 1L)));

        when(posteRepository.findById(2L))
                .thenReturn(Optional.of(new Poste(2L, "Poste 2", EtatPoste.FONCTIONNEL, 2L)));

        // Act
        List<Incident> resultats = service.filtrer(1L, null, null, null, null);

        // Assert
        assertEquals(1, resultats.size());
        assertEquals(incident1, resultats.get(0));
    }

    @Test
    void shouldFiltrerLesIncidentsWhenPeriodeDemandee() {
        // Arrange
        Incident incident1 = new Incident(1L, "Ecran noir", Priorite.HAUTE,
                Statut.OUVERT, 1L, LocalDateTime.of(2026, 12, 5, 10, 0), null);

        Incident incident2 = new Incident(2L, "Souris", Priorite.BASSE,
                Statut.OUVERT, 2L, LocalDateTime.of(2026, 12, 1, 10, 0), null);

        Incident incident3 = new Incident(3L, "Clavier", Priorite.BASSE,
                Statut.OUVERT, 3L, LocalDateTime.of(2026, 12, 9, 10, 0), null);

        when(repository.findAll()).thenReturn(List.of(incident1, incident2, incident3));

        // Act
        List<Incident> resultats = service.filtrer(null, null, null,
                LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 8));

        // Assert
        assertEquals(1, resultats.size());
        assertEquals(incident1, resultats.get(0));
    }

    @Test
    void shouldFiltrerLesIncidentsWhenPlusieursFiltresDemandes() {
        // Arrange
        Incident incident1 = new Incident(1L, "Ecran noir", Priorite.HAUTE,
                Statut.OUVERT, 1L, LocalDateTime.now(), null);

        Incident incident2 = new Incident(2L, "Souris", Priorite.BASSE,
                Statut.OUVERT, 2L, LocalDateTime.now(), null);

        Incident incident3 = new Incident(3L, "Clavier", Priorite.HAUTE,
                Statut.FERME, 3L, LocalDateTime.now(), null);

        when(repository.findAll()).thenReturn(List.of(incident1, incident2, incident3));

        // Act
        List<Incident> resultats = service.filtrer(null, Priorite.HAUTE,
                Statut.OUVERT, null, null);

        // Assert
        assertEquals(1, resultats.size());
        assertEquals(incident1, resultats.get(0));
    }

    // ---------- Tests d'export CSV ----------

    @Test
    void shouldExporterTousLesIncidentsWhenAucunFiltre() {
        // Arrange
        Incident incident1 = new Incident(1L, "Ecran noir", Priorite.HAUTE,
                Statut.OUVERT, 1L, LocalDateTime.now(), null);

        Incident incident2 = new Incident(2L, "Souris", Priorite.BASSE,
                Statut.OUVERT, 2L, LocalDateTime.now(), null);

        when(repository.findAll()).thenReturn(List.of(incident1, incident2));

        // Act
        String csv = service.exporterCsv(null, null, null, null, null);

        // Assert
        assertTrue(csv.contains("id,description,priorite,statut"));
        assertTrue(csv.contains("Ecran noir"));
        assertTrue(csv.contains("Souris"));
    }

    @Test
    void shouldExporterLesIncidentsWhenPrioriteDemandee() {
        // Arrange
        Incident incident1 = new Incident(1L, "Ecran noir", Priorite.HAUTE,
                Statut.OUVERT, 1L, LocalDateTime.now(), null);

        Incident incident2 = new Incident(2L, "Souris", Priorite.BASSE,
                Statut.OUVERT, 2L, LocalDateTime.now(), null);

        when(repository.findAll()).thenReturn(List.of(incident1, incident2));

        // Act
        String csv = service.exporterCsv(null, Priorite.HAUTE, null, null, null);

        // Assert
        assertTrue(csv.contains("Ecran noir"));
        assertFalse(csv.contains("Souris"));
    }

    @Test
    void shouldEchapperLesVirgulesEtGuillemetsWhenExportCsv() {
        // Arrange
        Incident incident = new Incident(1L, "Ecran \"Samsung\", en panne",
                Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);

        when(repository.findAll()).thenReturn(List.of(incident));

        // Act
        String csv = service.exporterCsv(null, null, null, null, null);

        // Assert
        assertTrue(csv.contains("\"Ecran \"\"Samsung\"\", en panne\""));
    }
    
    @Test
    void shouldEnregistrerChangementWhenStatutChange() {
        // Arrange
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.changerStatut(1L, Statut.EN_COURS);

        // Assert
        ArgumentCaptor<ChangementStatut> captor = ArgumentCaptor.forClass(ChangementStatut.class);
        verify(changementStatutRepository).save(captor.capture());
        assertEquals(1L, captor.getValue().getIncidentId());
        assertEquals(Statut.OUVERT, captor.getValue().getAncienStatut());
        assertEquals(Statut.EN_COURS, captor.getValue().getNouveauStatut());
    }

    @Test
    void shouldNePasEnregistrerChangementWhenStatutIdentique() {
        // Arrange
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.changerStatut(1L, Statut.OUVERT);

        // Assert
        verify(changementStatutRepository, never()).save(any(ChangementStatut.class));
    }

    @Test
    void shouldNePasEnregistrerChangementWhenIncidentFerme() {
        // Arrange
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.FERME, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));

        // Act
        assertThrows(IllegalStateException.class, () -> service.changerStatut(1L, Statut.EN_COURS));

        // Assert
        verify(changementStatutRepository, never()).save(any(ChangementStatut.class));
    }

    @Test
    void shouldEnregistrerChangementWhenAssignationPasseOuvertAAssigne() {
        // Arrange
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.assignerTechnicien(1L, "Jean Tremblay");

        // Assert
        ArgumentCaptor<ChangementStatut> captor = ArgumentCaptor.forClass(ChangementStatut.class);
        verify(changementStatutRepository).save(captor.capture());
        assertEquals(Statut.OUVERT, captor.getValue().getAncienStatut());
        assertEquals(Statut.ASSIGNE, captor.getValue().getNouveauStatut());
    }

    @Test
    void shouldRetournerHistoriqueWhenIncidentExiste() {
        // Arrange
        Incident incident = new Incident(1L, "Écran noir", Priorite.HAUTE, Statut.OUVERT, 1L, LocalDateTime.now(), null);
        List<ChangementStatut> historique = List.of(
                new ChangementStatut(1L, 1L, Statut.OUVERT, Statut.ASSIGNE, LocalDateTime.now()));
        when(repository.findById(1L)).thenReturn(Optional.of(incident));
        when(changementStatutRepository.findByIncidentId(1L)).thenReturn(historique);

        // Act
        List<ChangementStatut> resultat = service.listerHistorique(1L);

        // Assert
        assertEquals(1, resultat.size());
    }

    @Test
    void shouldLancerExceptionWhenHistoriqueIncidentInexistant() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RessourceIntrouvableException.class, () -> service.listerHistorique(99L));
    }
    
    // ---------- Outil de test ----------

    private Incident incidentAvecStatut(Statut statut) {
        return new Incident(1L, "Panne", Priorite.MOYENNE, statut, 1L, LocalDateTime.now(), null);
    }
}