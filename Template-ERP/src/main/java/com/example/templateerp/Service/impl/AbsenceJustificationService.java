package com.example.templateerp.Service.impl;

import com.example.templateerp.dao.Entities.AbsenceJustification;
import com.example.templateerp.dao.Entities.AbsenceRecord;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.enums.AbsenceType;
import com.example.templateerp.dao.enums.JustificationStatus;
import com.example.templateerp.dao.repositories.AbsenceJustificationRepository;
import com.example.templateerp.dao.repositories.AbsenceRecordRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AbsenceJustificationService {

    private final AbsenceJustificationRepository justificationRepository;
    private final AbsenceRecordRepository absenceRecordRepository;
    private final UserRepository userRepository;
    private final LogService logService;
    private final LeaveAbsenceIntegrationService integrationService;

    private static final String UPLOAD_DIR = "uploads/justifications/";

    @Transactional
    public AbsenceJustification submitJustification(Integer employeeId, LocalDate absenceDate,
                                                    String reason, MultipartFile document) throws IOException {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (justificationRepository.findByEmployeeAndDateAbsence(employee, absenceDate).isPresent()) {
            throw new RuntimeException("Justification already submitted for this date");
        }

        ensureAbsenceRecordExists(employee, absenceDate);

        AbsenceJustification justification = new AbsenceJustification();
        justification.setEmployee(employee);
        justification.setDateAbsence(absenceDate);
        justification.setReason(reason);

        if (document != null && !document.isEmpty()) {
            String filePath = saveDocument(document, employeeId, absenceDate);
            justification.setDocumentPath(filePath);
        }
        logService.log("ABSENCE_JUSTIFICATION_SUBMITTED",
                "Employee ID: " + employeeId + ", Date: " + absenceDate + ", Reason: " + reason);
        return justificationRepository.save(justification);
    }

    public List<AbsenceJustification> getJustificationsByEmployee(Integer employeeId) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return justificationRepository.findByEmployeeOrderBySubmittedAtDesc(employee);
    }

    public List<AbsenceJustification> getPendingJustifications() {
        return justificationRepository.findByStatusOrderBySubmittedAtDesc(JustificationStatus.EN_ATTENTE);
    }

    @Transactional
    public AbsenceJustification approveJustification(Integer justificationId, String processedBy, String hrComments) {
        AbsenceJustification justification = justificationRepository.findById(justificationId)
                .orElseThrow(() -> new RuntimeException("Justification not found"));

        justification.setStatus(JustificationStatus.APPROUVE);
        justification.setProcessedBy(processedBy);
        justification.setHrComments(hrComments);
        justification.setProcessedAt(LocalDateTime.now());

        integrationService.updateAbsenceRecordForJustification(
                justification.getEmployee(),
                justification.getDateAbsence(),
                true,
                "Justification approved: " + hrComments
        );
        logService.log("ABSENCE_JUSTIFICATION_APPROVED",
                "Justification ID: " + justificationId + ", Employee: " + justification.getEmployee().getId() +
                        ", Date: " + justification.getDateAbsence() + ", Processed by: " + processedBy);
        return justificationRepository.save(justification);
    }

    @Transactional
    public AbsenceJustification rejectJustification(Integer justificationId, String processedBy, String hrComments) {
        AbsenceJustification justification = justificationRepository.findById(justificationId)
                .orElseThrow(() -> new RuntimeException("Justification not found"));

        justification.setStatus(JustificationStatus.REJETE);
        justification.setProcessedBy(processedBy);
        justification.setHrComments(hrComments);
        justification.setProcessedAt(LocalDateTime.now());

        integrationService.updateAbsenceRecordForJustification(
                justification.getEmployee(),
                justification.getDateAbsence(),
                false,
                "Justification rejected: " + hrComments
        );
        logService.log("ABSENCE_JUSTIFICATION_REJECTED",
                "Justification ID: " + justificationId + ", Employee: " + justification.getEmployee().getId() +
                        ", Date: " + justification.getDateAbsence() + ", Processed by: " + processedBy);
        return justificationRepository.save(justification);
    }

    private void ensureAbsenceRecordExists(User employee, LocalDate absenceDate) {
        if (!absenceRecordRepository.findByEmployeeAndAbsenceDate(employee, absenceDate).isPresent()) {
            AbsenceRecord record = new AbsenceRecord();
            record.setEmployee(employee);
            record.setAbsenceDate(absenceDate);
            record.setAbsenceType(AbsenceType.UNJUSTIFIED);
            record.setCreatedBySystem(false);
            record.setIsPaid(false);
            record.setComments("Created for justification submission");
            absenceRecordRepository.save(record);
        }
    }

    private String saveDocument(MultipartFile file, Integer employeeId, LocalDate absenceDate) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = "justification_" + employeeId + "_" + absenceDate + "_" + UUID.randomUUID() + extension;

        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);

        return filePath.toString();
    }
}