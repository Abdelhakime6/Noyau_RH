package com.example.templateerp.Service.impl;

import com.example.templateerp.Dtos.Responses.DemandeCongeResponse;
import com.example.templateerp.config.PayrollConfig;
import com.example.templateerp.dao.Entities.DemandeConge;
import com.example.templateerp.dao.enums.LeaveType;
import com.example.templateerp.dao.repositories.DemandeCongeRepository;
import com.example.templateerp.dao.enums.CongeStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DemandeCongeService {

    private final DemandeCongeRepository demandeCongeRepository;
    private final LeaveAbsenceIntegrationService integrationService;
    private final LogService logService;

    public DemandeConge save(DemandeConge demande) {
        logService.log("LEAVE_REQUEST_CREATED",
                "Employee: " + demande.getEmploye().getId() +
                        ", Type: " + demande.getTypeConge() +
                        ", Period: " + demande.getDateDebut() + " to " + demande.getDateFin());
        return demandeCongeRepository.save(demande);

    }

    public List<DemandeConge> findByEmployeId(Integer employeId) {
        return demandeCongeRepository.findByEmployeId(employeId);
    }

    public List<DemandeConge> findAll() {
        return demandeCongeRepository.findAll();
    }

    public List<DemandeConge> findByStatut(CongeStatus statut) {
        return demandeCongeRepository.findByStatut(statut);
    }

    @Transactional
    public DemandeConge validerDemande(Integer demandeId) {
        DemandeConge demande = demandeCongeRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));

        LeaveType leaveType = LeaveType.fromString(demande.getTypeConge());
        if (leaveType == LeaveType.PAID_ANNUAL_LEAVE) {
            Integer employeId = demande.getEmploye().getId();
            long joursPris = calculerJoursPris(employeId, demandeId);
            long joursDemande = ChronoUnit.DAYS.between(demande.getDateDebut(), demande.getDateFin()) + 1;

            if (joursPris + joursDemande > PayrollConfig.ANNUAL_PAID_LEAVE_DAYS) {
                throw new IllegalStateException("Impossible de valider : dépassement du maximum annuel de "
                        + PayrollConfig.ANNUAL_PAID_LEAVE_DAYS + " jours.");
            }
        }

        demande.setStatut(CongeStatus.APPROUVE);
        demande.setDateValidation(LocalDate.now());

        DemandeConge savedDemande = demandeCongeRepository.save(demande);

        integrationService.createAbsenceRecordsForApprovedLeave(savedDemande);
        logService.log("LEAVE_REQUEST_APPROVED",
                "Request ID: " + demandeId +
                        ", Employee: " + savedDemande.getEmploye().getId() +
                        ", Type: " + savedDemande.getTypeConge() +
                        ", Period: " + savedDemande.getDateDebut() + " to " + savedDemande.getDateFin());
        return savedDemande;
    }

    @Transactional
    public DemandeConge refuserDemande(Integer demandeId) {
        DemandeConge demande = demandeCongeRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));

        demande.setStatut(CongeStatus.REJETE);
        demande.setDateValidation(LocalDate.now());
        logService.log("LEAVE_REQUEST_REJECTED",
                "Request ID: " + demandeId +
                        ", Employee: " + demande.getEmploye().getId() +
                        ", Type: " + demande.getTypeConge());
        return demandeCongeRepository.save(demande);
    }

    @Transactional
    public void cancelDemande(Integer demandeId) {
        DemandeConge demande = demandeCongeRepository.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande non trouvée"));

        if (demande.getStatut() == CongeStatus.APPROUVE) {
            integrationService.removeAbsenceRecordsForCancelledLeave(demande);
        }

        demandeCongeRepository.delete(demande);
        logService.log("LEAVE_REQUEST_CANCELLED",
                "Request ID: " + demandeId +
                        ", Employee: " + demande.getEmploye().getId() +
                        ", Status was: " + demande.getStatut());
    }

    public DemandeCongeResponse traiterDemande(DemandeConge demande) {
        long joursDemandes = ChronoUnit.DAYS.between(demande.getDateDebut(), demande.getDateFin()) + 1;
        long joursRestants = calculerJoursRestants(demande.getEmploye().getId());
        return new DemandeCongeResponse(demande, joursDemandes, joursRestants);
    }

    public long calculerJoursRestants(Integer employeId) {
        int currentYear = LocalDate.now().getYear();
        long totalPris = demandeCongeRepository.findByEmployeId(employeId).stream()
                .filter(d -> d.getDateDebut().getYear() == currentYear &&
                        d.getStatut() == CongeStatus.APPROUVE)
                .filter(d -> LeaveType.fromString(d.getTypeConge()) == LeaveType.PAID_ANNUAL_LEAVE)
                .mapToLong(d -> ChronoUnit.DAYS.between(d.getDateDebut(), d.getDateFin()) + 1)
                .sum();
        return PayrollConfig.ANNUAL_PAID_LEAVE_DAYS - totalPris;
    }

    public long calculateCongeDays(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    public void delete(Integer demandeId) {
        cancelDemande(demandeId);
    }

    public Optional<DemandeConge> findById(Integer demandeId) {
        return demandeCongeRepository.findById(demandeId);
    }

    public long calculateWorkingDays(LocalDate start, LocalDate end) {
        long totalDays = 0;
        LocalDate current = start;

        while (!current.isAfter(end)) {
            if (!isWeekend(current)) {
                totalDays++;
            }
            current = current.plusDays(1);
        }

        return totalDays;
    }

    private long calculerJoursPris(Integer employeId, Integer excludeDemandeId) {
        int currentYear = LocalDate.now().getYear();
        List<DemandeConge> demandes = demandeCongeRepository.findByEmployeId(employeId);
        return demandes.stream()
                .filter(d -> d.getStatut() == CongeStatus.APPROUVE &&
                        !d.getId().equals(excludeDemandeId))
                .filter(d -> d.getDateDebut().getYear() == currentYear)
                .filter(d -> LeaveType.fromString(d.getTypeConge()) == LeaveType.PAID_ANNUAL_LEAVE)
                .mapToLong(d -> ChronoUnit.DAYS.between(d.getDateDebut(), d.getDateFin()) + 1)
                .sum();
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek().getValue() >= 6;
    }
}