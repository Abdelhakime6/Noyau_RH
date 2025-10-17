package com.example.templateerp.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeductionDto {
    private Integer id;
    private String typeDeduction;
    private String libelle;
    private BigDecimal montant;
    private BigDecimal taux;
    private BigDecimal baseCalcul;
    private Boolean estImposable;
    private Integer ordreAffichage;
    private String commentaire;
}