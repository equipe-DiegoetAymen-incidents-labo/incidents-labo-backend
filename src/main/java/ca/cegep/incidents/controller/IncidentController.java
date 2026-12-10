package ca.cegep.incidents.controller;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.service.IncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ca.cegep.incidents.model.Priorite;
import ca.cegep.incidents.model.Statut;
import java.util.List;
import java.util.Map;
import ca.cegep.incidents.model.Commentaire;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import ca.cegep.incidents.model.ChangementStatut;

/** CONTRÔLEUR REST : signalement et suivi des incidents. */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Incident> lister(
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) Statut statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {

        return service.filtrer(localId, priorite, statut, du, au);
    }

    @GetMapping(value = "/export", produces = "text/csv;charset=UTF-8")
    public String exporterCsv(
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) Statut statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {

        return service.exporterCsv(localId, priorite, statut, du, au);
    }

    @GetMapping("/{id}")
    public Incident trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping("/{id}/commentaires")
    @ResponseStatus(HttpStatus.CREATED)
    public Commentaire ajouterCommentaire(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        return service.ajouterCommentaire(id, corps.get("auteur"), corps.get("texte"));
    }

    @GetMapping("/{id}/commentaires")
    public List<Commentaire> listerCommentaires(@PathVariable Long id) {
        return service.listerCommentaires(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident creer(@RequestBody Map<String, Object> corps) {
        String description = (String) corps.get("description");
        String prioriteTexte = (String) corps.get("priorite");
        Priorite priorite = prioriteTexte == null ? null : Priorite.valueOf(prioriteTexte);

        if (corps.get("posteId") == null) {
            throw new IllegalArgumentException("Le champ posteId est obligatoire");
        }

        Long posteId = Long.valueOf(corps.get("posteId").toString());
        String technicienAssigne = (String) corps.get("technicienAssigne");
        return service.creer(description, priorite, posteId, technicienAssigne);
    }

    @PutMapping("/{id}")
    public Incident modifier(@PathVariable Long id, @RequestBody Map<String, Object> corps) {
        String description = (String) corps.get("description");
        String prioriteTexte = (String) corps.get("priorite");
        Priorite priorite = prioriteTexte == null ? null : Priorite.valueOf(prioriteTexte);

        if (corps.get("posteId") == null) {
            throw new IllegalArgumentException("Le champ posteId est obligatoire");
        }

        Long posteId = Long.valueOf(corps.get("posteId").toString());
        String technicienAssigne = (String) corps.get("technicienAssigne");
        return service.modifier(id, description, priorite, posteId, technicienAssigne);
    }

    @PatchMapping("/{id}/statut")
    public Incident changerStatut(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        String statut = corps.get("statut");

        if (statut == null || statut.isBlank()) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }

        return service.changerStatut(id, Statut.valueOf(statut));
    }

    @PatchMapping("/{id}/assigner")
    public Incident assignerTechnicien(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        return service.assignerTechnicien(id, corps.get("technicien"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/delai-cible")
    public Map<String, Integer> delaiCible(@PathVariable Long id, @RequestParam int heuresEcoulees) {
        Incident incident = service.trouver(id);
        return Map.of("delaiCibleHeures", service.calculerDelaiCibleHeures(incident.getPriorite(), heuresEcoulees));
    }

    @GetMapping("/{id}/historique")
    public List<ChangementStatut> listerHistorique(@PathVariable Long id) {
        return service.listerHistorique(id);
    }
}
