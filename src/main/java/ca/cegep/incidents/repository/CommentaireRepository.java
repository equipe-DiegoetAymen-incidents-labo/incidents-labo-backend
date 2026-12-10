package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.Commentaire;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CommentaireRepository {

    private final Map<Long, Commentaire> commentaires = new LinkedHashMap<>();
    private long prochainId = 1;

    public Commentaire save(Commentaire commentaire) {
        if (commentaire.getId() == null) {
            commentaire.setId(prochainId++);
        }
        commentaires.put(commentaire.getId(), commentaire);
        return commentaire;
    }

    public List<Commentaire> findByIncidentId(Long incidentId) {
        List<Commentaire> resultats = new ArrayList<>();

        for (Commentaire commentaire : commentaires.values()) {
            if (incidentId.equals(commentaire.getIncidentId())) {
                resultats.add(commentaire);
            }
        }

        return resultats;
    }
}