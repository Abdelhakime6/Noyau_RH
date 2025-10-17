package com.example.templateerp.dao.Entities;

import com.example.templateerp.dao.enums.EmployeeStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "employee_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", nullable = false)
    @JsonIgnore
    private User user;

    private String nom;
    private String prenom;
    private String email;

    private String tel;
    private String address;
    private LocalDateTime birthDate;
    private String nationalId;
    private String emergencyContactPhone;
    private LocalDateTime dateRec;
    @ManyToOne
    @JoinColumn(name = "position_id")
    @JsonBackReference("position-employees")
    private Position position;
    private String manager;
    @Column(name = "salaire_base", precision = 10, scale = 2)
    private BigDecimal salaireBase;
    @Enumerated(EnumType.STRING)
    private EmployeeStatus status;

    @Column(name = "is_manager")
    private Boolean isManager = false;

    @ElementCollection
    @CollectionTable(name = "employee_competences", joinColumns = @JoinColumn(name = "employee_id"))
    @Column(name = "competence")
    private List<String> competences;

    @ManyToOne
    @JoinColumn(name = "department_id")
    @JsonIgnore
    private Department department;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getUserId() {
        return user != null ? user.getId() : null;
    }

    public void setUserId(Integer userId) {

    }

    @Column(name = "matricule")
    private String matricule;



    @Column(name = "date_embauche")
    private LocalDate dateEmbauche;

    @Column(name = "numero_securite_sociale")
    private String numeroSecuriteSociale;

    @Column(name = "situation_familiale")
    private String situationFamiliale;

    @Column(name = "nombre_personnes_charge")
    private Integer nombrePersonnesCharge;

    public BigDecimal getSalaireBase() {
        return this.salaireBase != null ? this.salaireBase : BigDecimal.ZERO;
    }

    public LocalDate getDateEmbauche() {
        return this.dateEmbauche;
    }

    public String getNumeroSecuriteSociale() {
        return this.numeroSecuriteSociale;
    }

    public String getSituationFamiliale() {
        return this.situationFamiliale;
    }

    public Integer getNombrePersonnesCharge() {
        return this.nombrePersonnesCharge != null ? this.nombrePersonnesCharge : 0;
    }

    public String getMatricule() {
        return this.matricule;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmployeeProfile that = (EmployeeProfile) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}