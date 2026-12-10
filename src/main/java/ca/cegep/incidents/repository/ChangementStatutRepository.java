package ca.cegep.incidents.repository;

import ca.cegep.incidents.model.ChangementStatut;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ChangementStatutRepository {

    private final Map<Long, ChangementStatut> changements = new LinkedHashMap<>();
    private long prochainId = 1;

    public ChangementStatut save(ChangementStatut changement) {
        if (changement.getId() == null) {
            changement.setId(prochainId++);
        }
        changements.put(changement.getId(), changement);
        return changement;
    }

    public List<ChangementStatut> findByIncidentId(Long incidentId) {
        List<ChangementStatut> resultats = new ArrayList<>();

        for (ChangementStatut changement : changements.values()) {
            if (incidentId.equals(changement.getIncidentId())) {
                resultats.add(changement);
            }
        }

        return resultats;
    }
}
