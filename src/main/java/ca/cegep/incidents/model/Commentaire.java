package ca.cegep.incidents.model;

import java.time.LocalDateTime;

public class Commentaire {

    private Long id;
    private Long incidentId;
    private String auteur;
    private String texte;
    private LocalDateTime date;

    public Commentaire() {
    }

    public Commentaire(Long id, Long incidentId, String auteur, String texte, LocalDateTime date) {
        this.id = id;
        this.incidentId = incidentId;
        this.auteur = auteur;
        this.texte = texte;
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

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}