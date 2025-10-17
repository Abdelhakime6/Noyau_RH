package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.TimeEntry;
import com.example.templateerp.dao.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {
    Optional<TimeEntry> findFirstByEmployeeAndCheckOutTimeIsNullOrderByCheckInTimeDesc(User employee);
    List<TimeEntry> findAllByEmployeeOrderByCheckInTimeDesc(User employee);
    boolean existsByEmployeeAndCheckInTimeBetween(User employee, LocalDateTime start, LocalDateTime end);

    List<TimeEntry> findByEmployeeAndCheckInTimeBetween(User user, LocalDateTime startDate, LocalDateTime endDate);
}