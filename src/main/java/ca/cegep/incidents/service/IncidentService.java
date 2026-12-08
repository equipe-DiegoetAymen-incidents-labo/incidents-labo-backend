package ca.cegep.incidents.service;

import ca.cegep.incidents.exception.RessourceIntrouvableException;
import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.repository.IncidentRepository;
import ca.cegep.incidents.repository.PosteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Logique métier des incidents. */
@Service
public class IncidentService {

    private static final int FACTEUR_HAUTE = 2;
    private static final int DIVISEUR_BASSE = 2;
    private static final int PLAFOND_HAUTE = 4;
    private static final int PLAFOND_MOYENNE = 24;
    private static final int PLAFOND_BASSE = 72;

    private final IncidentRepository repository;
    private final PosteRepository posteRepository;

    public IncidentService(IncidentRepository repository, PosteRepository posteRepository) {
        this.repository = repository;
        this.posteRepository = posteRepository;
    }
    public List<Incident> lister() {
        return repository.findAll();
    }

    public Incident trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Incident", id));
    }

    public Incident creer(String description, String priorite, Long posteId, String technicienAssigne) {
        validerChamps(description, priorite, posteId);

        Incident incident = new Incident(null, description, priorite, "OUVERT", posteId,
                LocalDateTime.now(), technicienAssigne);
        return repository.save(incident);
    }

    public Incident modifier(Long id, String description, String priorite, Long posteId, String technicienAssigne) {
        Incident incident = trouver(id);

        validerChamps(description, priorite, posteId);

        incident.setDescription(description);
        incident.setPriorite(priorite);
        incident.setPosteId(posteId);
        incident.setTechnicienAssigne(technicienAssigne);
        return repository.save(incident);
    }

    private void validerChamps(String description, String priorite, Long posteId) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (priorite == null || priorite.isBlank()) {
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

        public Incident changerStatut(Long id, String nouveauStatut) {
        Incident incident = trouver(id);
        if ("FERME".equals(incident.getStatut())) {
            throw new IllegalStateException("Un incident fermé ne peut plus changer de statut");
        }
        incident.setStatut(nouveauStatut);
        return repository.save(incident);
    }

    /**
     * Assigne un technicien à un incident et met à jour son statut.
     * Code smell volontaire (semaine 6) : Long Method — cette méthode mélange validation,
     * mise en forme du nom, journalisation et transition de statut, au lieu de déléguer
     * chacune de ces responsabilités à une méthode dédiée.
     */
    public Incident assignerTechnicien(Long id, String technicien) {
        Incident incident = trouver(id);

        if (incident.getStatut().equals("RESOLU") || incident.getStatut().equals("FERME")) {
            throw new IllegalStateException("Impossible d'assigner un technicien à un incident résolu ou fermé");
        }

        if (technicien == null || technicien.isBlank()) {
            throw new IllegalArgumentException("Le nom du technicien est obligatoire");
        }

        incident.setTechnicienAssigne(formaterNom(technicien));

        if (incident.getStatut().equals("OUVERT")) {
            incident.setStatut("ASSIGNE");
        } else if (incident.getStatut().equals("ASSIGNE")) {
            incident.setStatut("ASSIGNE");
        } else if (incident.getStatut().equals("EN_COURS")) {
            incident.setStatut("EN_COURS");
        }

        System.out.println("Technicien " + incident.getTechnicienAssigne()
                + " assigné à l'incident #" + incident.getId());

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

    /**
     * Calcule le délai cible de résolution (en heures) selon la priorité, plafonné.
     */
    public int calculerDelaiCibleHeures(String priorite, int heuresEcoulees) {
        int delai = 0;

        if (heuresEcoulees > 0) {
            if (priorite.equals("HAUTE")) {
                delai = plafonner(heuresEcoulees * FACTEUR_HAUTE, PLAFOND_HAUTE);
            } else if (priorite.equals("MOYENNE")) {
                delai = plafonner(heuresEcoulees, PLAFOND_MOYENNE);
            } else {
                delai = plafonner(heuresEcoulees / DIVISEUR_BASSE, PLAFOND_BASSE);
            }
        }

        return delai;
    }

    private int plafonner(int valeur, int plafond) {
        if (valeur > plafond) {
            return plafond;
        }
        return valeur;
    }
}
