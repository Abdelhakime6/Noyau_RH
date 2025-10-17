package com.example.templateerp.dao.Entities;

import com.example.templateerp.dao.enums.ContractType;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contracts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonManagedReference
    private EmployeeProfile employee;

    @Column(name = "company_name")
    private String NomEntreprise;

    @Column(name = "company_address")
    private String AddresseEntreprise;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type")
    private ContractType contractType;

    @Column(name = "start_date")
    private LocalDate DateDebut;

    @Column(name = "end_date")
    private LocalDate DateFin;

    @Column(name = "salary", precision = 10, scale = 2)
    private BigDecimal salaire;

    @Column(name = "period_essai_mois")
    private Integer PeriodeEssaiMois;

    @Column(name = "Conge_annuel_jours")
    private Integer Conge_annuel;

    @Lob
    @Column(name = "clauses_speciales")
    private String Clauses_speciales;

    @Column(name = "location")
    private String Location;

    @Column(name = "pdf_file_path")
    private String pdfFilePath;
}
