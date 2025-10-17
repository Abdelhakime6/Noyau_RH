package com.example.templateerp.Service.impl;

import com.example.templateerp.dao.Entities.*;
import com.example.templateerp.dao.enums.AbsenceType;
import com.example.templateerp.dao.enums.CongeStatus;
import com.example.templateerp.dao.enums.LeaveType;
import com.example.templateerp.dao.repositories.AbsenceRecordRepository;
import com.example.templateerp.dao.repositories.DemandeCongeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;


@Service
@RequiredArgsConstructor
public class LeaveAbsenceIntegrationService {

    private final AbsenceRecordRepository absenceRecordRepository;
    private final DemandeCongeRepository demandeCongeRepository;


    @Transactional
    public void createAbsenceRecordsForApprovedLeave(DemandeConge approvedLeave) {
        if (approvedLeave.getStatut() != CongeStatus.APPROUVE) {
            throw new IllegalArgumentException("Leave request must be approved");
        }

        LeaveType leaveType = LeaveType.fromString(approvedLeave.getTypeConge());
        AbsenceType absenceType = mapLeaveTypeToAbsenceType(leaveType);
        boolean isPaid = leaveType.isPaid();

        LocalDate currentDate = approvedLeave.getDateDebut();
        LocalDate endDate = approvedLeave.getDateFin();

        while (!currentDate.isAfter(endDate)) {
            if (!isWeekend(currentDate)) {
                createAbsenceRecordIfNotExists(
                        approvedLeave.getEmploye().getUser(),
                        currentDate,
                        absenceType,
                        isPaid,
                        false,
                        "Approved leave: " + approvedLeave.getTypeConge()
                );
            }
            currentDate = currentDate.plusDays(1);
        }
    }


    @Transactional
    public void removeAbsenceRecordsForCancelledLeave(DemandeConge cancelledLeave) {
        LocalDate currentDate = cancelledLeave.getDateDebut();
        LocalDate endDate = cancelledLeave.getDateFin();

        while (!currentDate.isAfter(endDate)) {
            absenceRecordRepository.findByEmployeeAndAbsenceDate(
                    cancelledLeave.getEmploye().getUser(), currentDate
            ).ifPresent(record -> {
                if (record.getAbsenceType() != AbsenceType.UNJUSTIFIED) {
                    absenceRecordRepository.delete(record);
                }
            });
            currentDate = currentDate.plusDays(1);
        }
    }

    @Transactional
    public void updateAbsenceRecordForJustification(User employee, LocalDate absenceDate,
                                                    boolean approved, String comments) {
        absenceRecordRepository.findByEmployeeAndAbsenceDate(employee, absenceDate)
                .ifPresent(record -> {
                    if (approved) {
                        record.setAbsenceType(AbsenceType.JUSTIFIED);
                        record.setIsPaid(true);
                    } else {
                        record.setAbsenceType(AbsenceType.UNJUSTIFIED);
                        record.setIsPaid(false);
                    }
                    record.setComments(comments);
                    absenceRecordRepository.save(record);
                });
    }


    public boolean hasApprovedLeaveForDate(User employee, LocalDate date) {
        List<DemandeConge> approvedLeaves = demandeCongeRepository.findByEmployeId(
                employee.getEmployeeProfile().getId()
        );

        return approvedLeaves.stream()
                .filter(leave -> leave.getStatut() == CongeStatus.APPROUVE)
                .anyMatch(leave -> !date.isBefore(leave.getDateDebut()) &&
                        !date.isAfter(leave.getDateFin()));
    }

    private void createAbsenceRecordIfNotExists(User employee, LocalDate date,
                                                AbsenceType absenceType, boolean isPaid,
                                                boolean systemGenerated, String comments) {
        if (!absenceRecordRepository.findByEmployeeAndAbsenceDate(employee, date).isPresent()) {
            AbsenceRecord record = new AbsenceRecord();
            record.setEmployee(employee);
            record.setAbsenceDate(date);
            record.setAbsenceType(absenceType);
            record.setIsPaid(isPaid);
            record.setCreatedBySystem(systemGenerated);
            record.setComments(comments);
            absenceRecordRepository.save(record);
        }
    }

    private AbsenceType mapLeaveTypeToAbsenceType(LeaveType leaveType) {
        return switch (leaveType) {
            case SICK_LEAVE -> AbsenceType.SICK_LEAVE;
            case PAID_ANNUAL_LEAVE, MATERNITY_LEAVE, PATERNITY_LEAVE,
                 EMERGENCY_LEAVE, UNPAID_LEAVE, STUDY_LEAVE -> AbsenceType.APPROVED_LEAVE;
        };
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek().getValue() >= 6;
    }
}