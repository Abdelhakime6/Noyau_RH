package com.example.templateerp.dao.Entities;

import com.example.templateerp.dao.enums.AbsenceType;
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
@Table(name = "absence_records")
    public class AbsenceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Column(name = "absence_date", nullable = false)
    private LocalDate absenceDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "absence_type")
    private AbsenceType absenceType = AbsenceType.UNJUSTIFIED;

    @Column(name = "is_paid")
    private Boolean isPaid = false;

    @Column(name = "created_by_system")
    private Boolean createdBySystem = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "comments")
    private String comments;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
