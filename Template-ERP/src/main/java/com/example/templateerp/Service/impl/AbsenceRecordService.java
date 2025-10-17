package com.example.templateerp.Service.impl;

import com.example.templateerp.Dtos.AbsenceRecordDto;
import com.example.templateerp.dao.Entities.AbsenceRecord;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.enums.AbsenceType;
import com.example.templateerp.dao.repositories.AbsenceRecordRepository;
import com.example.templateerp.dao.repositories.TimeEntryRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbsenceRecordService {

    private final AbsenceRecordRepository absenceRecordRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final UserRepository userRepository;
    private final LogService logService;
    private final LeaveAbsenceIntegrationService integrationService;

    @Transactional
    public void processAbsencesFromTimeTracking(LocalDate date) {
        List<User> allEmployees = userRepository.findAll();
        logService.log("ABSENCE_PROCESSING_STARTED", "Processing absences for date: " + date);
        for (User employee : allEmployees) {
            if (integrationService.hasApprovedLeaveForDate(employee, date)) {
                continue;
            }

            boolean hasCheckIn = timeEntryRepository.existsByEmployeeAndCheckInTimeBetween(
                    employee,
                    date.atStartOfDay(),
                    date.atTime(17, 59, 59)
            );

            if (!hasCheckIn && !isWeekend(date)) {
                if (!absenceRecordRepository.findByEmployeeAndAbsenceDate(employee, date).isPresent()) {
                    createAbsenceRecord(employee, date, true, "System Generated");
                }
            }
        }
        logService.log("ABSENCE_PROCESSING_COMPLETED", "Completed processing absences for date: " + date);
    }



    public AbsenceRecord createAbsenceRecord(User employee, LocalDate date, boolean systemGenerated, String comments) {
        AbsenceRecord record = new AbsenceRecord();
        record.setEmployee(employee);
        record.setAbsenceDate(date);
        record.setAbsenceType(AbsenceType.UNJUSTIFIED);
        record.setCreatedBySystem(systemGenerated);
        record.setIsPaid(false);
        record.setComments(comments);
        logService.log("ABSENCE_RECORD_CREATED",
                "Employee: " + employee.getId() + ", Date: " + date +
                        ", System Generated: " + systemGenerated + ", Type: " + record.getAbsenceType());
        return absenceRecordRepository.save(record);
    }

    public void deleteAbsenceRecord(Integer recordId) {
        logService.log("ABSENCE_RECORD_DELETED", "Record ID: " + recordId);
        absenceRecordRepository.deleteById(recordId);

    }

    public List<AbsenceRecord> getAbsencesByEmployee(Integer employeeId) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return absenceRecordRepository.findByEmployeeOrderByAbsenceDateDesc(employee);
    }

    public List<AbsenceRecord> getUnjustifiedAbsencesByEmployee(Integer employeeId) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return absenceRecordRepository.findByEmployeeAndAbsenceType(employee, AbsenceType.UNJUSTIFIED);
    }

    public List<AbsenceRecord> getSystemGeneratedAbsences() {
        return absenceRecordRepository.findByCreatedBySystemTrue();
    }

    public Long countUnjustifiedAbsences(Integer employeeId, Integer month, Integer year) {
        return absenceRecordRepository.countByEmployeeAndTypeAndMonthAndYear(
                employeeId, AbsenceType.UNJUSTIFIED, month, year);
    }

    public Long countUnpaidAbsences(Integer employeeId, Integer month, Integer year) {
        List<AbsenceRecord> monthlyAbsences = absenceRecordRepository
                .findByEmployeeAndMonthAndYear(employeeId, month, year);

        return monthlyAbsences.stream()
                .filter(record -> !record.getIsPaid())
                .count();
    }

    public AbsenceRecordDto toDto(AbsenceRecord record) {
        AbsenceRecordDto dto = new AbsenceRecordDto();
        dto.setId(record.getId());
        dto.setEmployeeId(record.getEmployee().getId());
        dto.setEmployeeName(record.getEmployee().getPrenom() + " " + record.getEmployee().getNom());
        dto.setAbsenceDate(record.getAbsenceDate());
        dto.setAbsenceType(record.getAbsenceType());
        dto.setIsPaid(record.getIsPaid());
        dto.setCreatedBySystem(record.getCreatedBySystem());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setComments(record.getComments());
        return dto;
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek().getValue() >= 6; // Saturday = 6, Sunday = 7
    }
}