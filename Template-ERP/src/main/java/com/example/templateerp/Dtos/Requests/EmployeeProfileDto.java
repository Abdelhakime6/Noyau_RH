package com.example.templateerp.Dtos.Requests;

import com.example.templateerp.dao.Entities.Department;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.enums.EmployeeStatus;
import jakarta.persistence.Column;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class EmployeeProfileDto {

    private Integer id;
    private String nom;
    private String prenom;
    private Integer userId;
    private String tel;
    private String address;
    private LocalDateTime birthDate;
    private String nationalId;
    private String emergencyContactPhone;
    private LocalDateTime dateRec;
    private String department;
    private String position;
    private String manager;
    private Boolean isManager;
    private BigDecimal SalaireBase;
    private EmployeeStatus status;
    private List<String> competences;
    private String Matricule;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDate dateEmbauche;
    private String numeroSecuriteSociale;
    private String situationFamiliale;
    private Integer nombrePersonnesCharge;

    public EmployeeProfileDto(EmployeeProfile profile) {
        if (profile.getUser() != null) {
            this.nom = profile.getUser().getNom();
            this.prenom = profile.getUser().getPrenom();
        }
        this.id = profile.getId();
        this.userId = profile.getUserId();
        this.tel = profile.getTel();
        this.address = profile.getAddress();
        this.birthDate = profile.getBirthDate();
        this.nationalId = profile.getNationalId();
        this.emergencyContactPhone = profile.getEmergencyContactPhone();
        this.dateRec = profile.getDateRec();

        if (profile.getDepartment() != null) {
            this.department = profile.getDepartment().getNom();
        }

        if(profile.getPosition() != null){
            this.position = profile.getPosition().getTitre();
        }
        this.situationFamiliale = profile.getSituationFamiliale();
        this.dateEmbauche = profile.getDateEmbauche();
        this.nombrePersonnesCharge = profile.getNombrePersonnesCharge();
        this.manager = profile.getManager();
        this.SalaireBase = profile.getSalaireBase();
        this.status = profile.getStatus();
        this.competences = profile.getCompetences();
        this.createdAt = profile.getCreatedAt();
        this.updatedAt = profile.getUpdatedAt();
    }


}