package com.example.templateerp.Dtos.Requests;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaieRequest {
    private Integer employeeId;
    private Integer mois;
    private Integer annee;
    private LocalDate datePaiement;

    // Heures supplémentaires
    private BigDecimal heuresSup25;
    private BigDecimal heuresSup50;
    private BigDecimal heuresSup100;

    // Primes spécifiques (optionnel)
    private BigDecimal primeResponsabilite;
    private BigDecimal autresPrimes;

    // Déductions spécifiques (optionnel)
    private List<DeductionRequest> deductionsSpecifiques;

    private String modePaiement;
    private String numeroVirement;
    private String commentaires;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductionRequest {
        private String typeDeduction;
        private String libelle;
        private BigDecimal montant;
        private String commentaire;
    }
}