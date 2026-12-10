package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import ca.cegep.incidents.model.Commentaire;
import ca.cegep.incidents.repository.CommentaireRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import ca.cegep.incidents.model.Poste;
import java.time.LocalDateTime;
import java.util.List;
import ca.cegep.incidents.model.ChangementStatut;
import ca.cegep.incidents.repository.ChangementStatutRepository;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private static final Logger logger = LoggerFactory.getLogger(IncidentService.class);
    
    private final IncidentRepository repository;
    private final PosteRepository posteRepository;
    private final CommentaireRepository commentaireRepository;
    private final ChangementStatutRepository changementStatutRepository;


    public IncidentService(IncidentRepository repository, PosteRepository posteRepository, CommentaireRepository commentaireRepository, ChangementStatutRepository changementStatutRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
        this.commentaireRepository = commentaireRepository;
        this.changementStatutRepository = changementStatutRepository;
    }
    public List<Incident> lister() {
        return repository.findAll();
    }

    public List<Incident> filtrer(Long localId, Priorite priorite, Statut statut, LocalDate du, LocalDate au) {
        List<Incident> resultats = new ArrayList<>();

        for (Incident incident : repository.findAll()) {

            if (priorite != null && incident.getPriorite() != priorite) {
                continue;
            }

            if (statut != null && incident.getStatut() != statut) {
                continue;
            }

            if (localId != null) {
                Poste poste = posteRepository.findById(incident.getPosteId()).orElse(null);

                if (poste == null || !localId.equals(poste.getLocalId())) {
                    continue;
                }
            }

            LocalDate date = incident.getDateSignalement().toLocalDate();

            if (du != null && date.isBefore(du)) {
                continue;
            }

            if (au != null && date.isAfter(au)) {
                continue;
            }

            resultats.add(incident);
        }

        return resultats;
    }

    public String exporterCsv(Long localId, Priorite priorite, Statut statut, LocalDate du, LocalDate au) {
        List<Incident> incidents = filtrer(localId, priorite, statut, du, au);

        StringBuilder csv = new StringBuilder();
        csv.append("id,description,priorite,statut,posteId,dateSignalement,technicienAssigne\n");

        for (Incident incident : incidents) {
            csv.append(incident.getId()).append(",");
            csv.append(echapperCsv(incident.getDescription())).append(",");
            csv.append(incident.getPriorite()).append(",");
            csv.append(incident.getStatut()).append(",");
            csv.append(incident.getPosteId()).append(",");
            csv.append(incident.getDateSignalement()).append(",");
            csv.append(echapperCsv(incident.getTechnicienAssigne())).append("\n");
        }

        return csv.toString();
    }

    private String echapperCsv(String valeur) {
        if (valeur == null) {
            return "";
        }

        return "\"" + valeur.replace("\"", "\"\"") + "\"";
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    public Commentaire ajouterCommentaire(Long id, String auteur, String texte) {
        trouver(id);

        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le texte du commentaire est obligatoire");
        }

        Commentaire commentaire = new Commentaire(null, id, auteur, texte, LocalDateTime.now());

        return commentaireRepository.save(commentaire);
    }

    public List<Commentaire> listerCommentaires(Long id) {
        trouver(id);
        return commentaireRepository.findByIncidentId(id);
    }

    public Incident creer(String description, Priorite priorite, Long posteId, String technicienAssigne) {
        validerChamps(description, priorite, posteId);

        Incident incident = new Incident(null, description, priorite, Statut.OUVERT, posteId,
                LocalDateTime.now(), technicienAssigne);
        return repository.save(incident);
    }

    public Incident modifier(Long id, String description, Priorite priorite, Long posteId, String technicienAssigne) {
        Incident incident = trouver(id);

        validerChamps(description, priorite, posteId);

        incident.setDescription(description);
        incident.setPriorite(priorite);
        incident.setPosteId(posteId);
        incident.setTechnicienAssigne(technicienAssigne);
        return repository.save(incident);
    }

    private void validerChamps(String description, Priorite priorite, Long posteId) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        if (posteId == null) {
            throw new IllegalArgumentException("Le posteId est obligatoire");
        }
        verifierPosteExiste(posteId);
    }

    private void verifierPosteExiste(Long posteId) {
        posteRepository.findById(posteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Poste", posteId));
    }

    public void supprimer(Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    public Incident changerStatut(Long id, Statut nouveauStatut) {
        Incident incident = trouver(id);

        if (incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Un incident fermé ne peut plus changer de statut");
        }

        enregistrerChangementStatut(incident, nouveauStatut);
        incident.setStatut(nouveauStatut);
        return repository.save(incident);
    }

    /**
     * Assigne un technicien à un incident et met à jour son statut.
     */
    public Incident assignerTechnicien(Long id, String technicien) {
        Incident incident = trouver(id);

        if (incident.getStatut() == Statut.RESOLU || incident.getStatut() == Statut.FERME) {
            throw new IllegalStateException("Impossible d'assigner un technicien à un incident résolu ou fermé");
        }

        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }

        incident.setTechnicienAssigne(formaterNom(technicien));

        Statut nouveauStatut = determinerStatutApresAssignation(incident.getStatut());
        enregistrerChangementStatut(incident, nouveauStatut);
        incident.setStatut(nouveauStatut);
        enregistrerChangementStatut(incident, nouveauStatut);

        logger.info("Technicien {} assigné à l'incident #{}",
                incident.getTechnicienAssigne(), incident.getId());

        return repository.save(incident);
    }

    private String formaterNom(String technicien) {
        String nomNettoye = technicien.trim();
        StringBuilder nomMisEnForme = new StringBuilder();

        for (int i = 0; i < nomNettoye.length(); i++) {
            char caractere = nomNettoye.charAt(i);
            if (i == 0) {
                nomMisEnForme.append(Character.toUpperCase(caractere));
            } else {
                nomMisEnForme.append(Character.toLowerCase(caractere));
            }
        }

        return nomMisEnForme.toString();
    }


    private Statut determinerStatutApresAssignation(Statut statut) {
        if (statut == Statut.OUVERT) {
            return Statut.ASSIGNE;
        }
        return statut;
    }

    /**
     * Calcule le délai cible de résolution (en heures) selon la priorité, plafonné.
     */
    public int calculerDelaiCibleHeures(Priorite priorite, int heuresEcoulees) {
        int delai = 0;

        if (heuresEcoulees > 0) {
            delai = plafonner(
                    heuresEcoulees * priorite.getFacteur() / priorite.getDiviseur(),
                    priorite.getPlafond());
        }

        return delai;
    }

    private int plafonner(int valeur, int plafond) {
        if (valeur > plafond) {
            return plafond;
        }
        return valeur;
    }

    public List<ChangementStatut> listerHistorique(Long id) {
        trouver(id); // lance l'exception « introuvable » si l'incident n'existe pas
        return changementStatutRepository.findByIncidentId(id);
    }

    private void enregistrerChangementStatut(Incident incident, Statut nouveauStatut) {
        if (incident.getStatut() == nouveauStatut) {
            return;
        }
        changementStatutRepository.save(new ChangementStatut(null, incident.getId(),
            incident.getStatut(), nouveauStatut, LocalDateTime.now()));
    }
}
