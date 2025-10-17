package com.example.templateerp.Dtos.Requests;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateResumeTravailRequest {
    private Integer joursTravailles;
    private Integer joursAbsence;
    private Integer joursConge;
    private Integer joursMaladie;

    private BigDecimal heuresNormales;
    private BigDecimal heuresSupplementaires;
    private BigDecimal heuresNuit;
    private Integer retardsMinutes;

    private BigDecimal primeAssiduite;
    private BigDecimal primeRendement;
    private BigDecimal avances;
    private BigDecimal prets;

    private String commentaires;
}