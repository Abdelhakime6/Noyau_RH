package com.example.templateerp.dao.Entities;

import com.example.templateerp.dao.enums.JustificationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "absence_justifications")
public class AbsenceJustification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Column(name = "date_absence", nullable = false)
    private LocalDate dateAbsence;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "document_path")
    private String documentPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private JustificationStatus status = JustificationStatus.EN_ATTENTE;

    @Column(name = "hr_comments", columnDefinition = "TEXT")
    private String hrComments;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "processed_by")
    private String processedBy;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}

