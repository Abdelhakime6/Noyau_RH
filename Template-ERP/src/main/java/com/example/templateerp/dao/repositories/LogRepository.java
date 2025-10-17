package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.Log;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {

    // Find all logs ordered by timestamp descending
    List<Log> findAllByOrderByTimestampDesc();

    // Find logs by date range
    Page<Log> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Find logs by username (case insensitive)
    Page<Log> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

    // Find logs by action (case insensitive)
    Page<Log> findByActionContainingIgnoreCase(String action, Pageable pageable);

    // Find logs by date range and username
    Page<Log> findByTimestampBetweenAndUsernameContainingIgnoreCase(
            LocalDateTime startDate, LocalDateTime endDate, String username, Pageable pageable);

    // Find logs by date range and action
    Page<Log> findByTimestampBetweenAndActionContainingIgnoreCase(
            LocalDateTime startDate, LocalDateTime endDate, String action, Pageable pageable);

    // Find logs by username and action
    Page<Log> findByUsernameContainingIgnoreCaseAndActionContainingIgnoreCase(
            String username, String action, Pageable pageable);

    // Find logs by all criteria
    Page<Log> findByTimestampBetweenAndUsernameContainingIgnoreCaseAndActionContainingIgnoreCase(
            LocalDateTime startDate, LocalDateTime endDate, String username, String action, Pageable pageable);

    // Statistics queries
    @Query("SELECT COUNT(DISTINCT l.username) FROM Log l")
    long countDistinctByUsername();

    long countByTimestampAfter(LocalDateTime timestamp);

    // Delete old logs (use with caution)
    @Modifying
    @Transactional
    long deleteByTimestampBefore(LocalDateTime timestamp);
}