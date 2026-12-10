package ca.cegep.incidents.model;

import java.time.LocalDateTime;

/** Une entrée de l'historique : le statut d'un incident a changé. */
public class ChangementStatut {

    private Long id;
    private Long incidentId;
    private Statut ancienStatut;
    private Statut nouveauStatut;
    private LocalDateTime date;

    public ChangementStatut() {
    }

    public ChangementStatut(Long id, Long incidentId, Statut ancienStatut, Statut nouveauStatut,
            LocalDateTime date) {
        this.id = id;
        this.incidentId = incidentId;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(Long incidentId) {
        this.incidentId = incidentId;
    }

    public Statut getAncienStatut() {
        return ancienStatut;
    }

    public void setAncienStatut(Statut ancienStatut) {
        this.ancienStatut = ancienStatut;
    }

    public Statut getNouveauStatut() {
        return nouveauStatut;
    }

    public void setNouveauStatut(Statut nouveauStatut) {
        this.nouveauStatut = nouveauStatut;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
