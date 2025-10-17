package com.example.templateerp.Dtos.Responses;

import com.example.templateerp.dao.Entities.DemandeConge;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class DemandeCongeResponse {
    private Integer id;
    private String typeConge;
    private String motif;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String statut;
    private long joursDemandes;
    private long joursRestants;

    public DemandeCongeResponse(DemandeConge demande, long joursDemandes, long joursRestants) {
        this.id = demande.getId();
        this.typeConge = demande.getTypeConge();
        this.motif = demande.getMotif();
        this.dateDebut = demande.getDateDebut();
        this.dateFin = demande.getDateFin();
        this.statut = demande.getStatut().name();
        this.joursDemandes = joursDemandes;
        this.joursRestants = joursRestants;
    }
}