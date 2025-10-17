package com.example.templateerp.Dtos.Requests;

import com.example.templateerp.dao.enums.ContractType;
import jakarta.persistence.Column;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractRequest {
    private Integer employeeId;
    private String NomEntreprise;
    private String AddresseEntreprise;
    private ContractType contractType;
    private LocalDate DateDebut;
    private LocalDate DateFin;
    private BigDecimal salaire;
    private Integer periodeEssaiMois;
    private Integer congeAnnuel;
    private String ClausesSpeciales;
    private String Location;
}
