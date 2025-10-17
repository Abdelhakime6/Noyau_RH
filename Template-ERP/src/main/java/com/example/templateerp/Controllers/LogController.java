package com.example.templateerp.Controllers;

import com.example.templateerp.dao.Entities.Log;
import com.example.templateerp.dao.repositories.LogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/audit")
public class LogController {

    @Autowired
    private LogRepository logRepository;

    /**
     * Get audit logs with optional filtering and pagination
     */
    @GetMapping("/logs")
    public ResponseEntity<List<Log>> getAuditLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        try {
            // Create pageable with sorting by timestamp descending
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));

            List<Log> logs;

            // Apply filters if provided
            if (startDate != null || endDate != null || username != null || action != null) {
                logs = getFilteredLogs(startDate, endDate, username, action, pageable);
            } else {
                // Get all logs with pagination
                Page<Log> logPage = logRepository.findAll(pageable);
                logs = logPage.getContent();
            }

            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            System.err.println("Error fetching audit logs: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get filtered logs based on criteria
     */
    private List<Log> getFilteredLogs(LocalDateTime startDate, LocalDateTime endDate,
                                      String username, String action, Pageable pageable) {

        // Build dynamic query based on provided filters
        if (startDate != null && endDate != null && username != null && action != null) {
            return logRepository.findByTimestampBetweenAndUsernameContainingIgnoreCaseAndActionContainingIgnoreCase(
                    startDate, endDate, username, action, pageable).getContent();
        } else if (startDate != null && endDate != null && username != null) {
            return logRepository.findByTimestampBetweenAndUsernameContainingIgnoreCase(
                    startDate, endDate, username, pageable).getContent();
        } else if (startDate != null && endDate != null && action != null) {
            return logRepository.findByTimestampBetweenAndActionContainingIgnoreCase(
                    startDate, endDate, action, pageable).getContent();
        } else if (startDate != null && endDate != null) {
            return logRepository.findByTimestampBetween(startDate, endDate, pageable).getContent();
        } else if (username != null && action != null) {
            return logRepository.findByUsernameContainingIgnoreCaseAndActionContainingIgnoreCase(
                    username, action, pageable).getContent();
        } else if (username != null) {
            return logRepository.findByUsernameContainingIgnoreCase(username, pageable).getContent();
        } else if (action != null) {
            return logRepository.findByActionContainingIgnoreCase(action, pageable).getContent();
        } else {
            // Fallback to all logs
            return logRepository.findAll(pageable).getContent();
        }
    }

    /**
     * Download audit logs as CSV file
     */
    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadAuditLogs() {
        try {
            List<Log> logs = logRepository.findAllByOrderByTimestampDesc();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PrintWriter writer = new PrintWriter(out, true, StandardCharsets.UTF_8);

            // CSV header
            writer.println("ID,Action,Username,Timestamp,Details");

            // CSV data
            for (Log log : logs) {
                writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\"%n",
                        log.getId(),
                        escapeCsvField(log.getAction()),
                        escapeCsvField(log.getUsername()),
                        log.getTimestamp().toString(),
                        escapeCsvField(log.getDetails()));
            }
            writer.flush();

            byte[] csvData = out.toByteArray();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=audit-logs.csv")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(csvData);
        } catch (Exception e) {
            System.err.println("Error generating CSV: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get audit statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<AuditStatistics> getAuditStatistics() {
        try {
            long totalLogs = logRepository.count();
            long uniqueUsers = logRepository.countDistinctByUsername();

            // Get logs from last 24 hours
            LocalDateTime yesterday = LocalDateTime.now().minusHours(24);
            long recentLogs = logRepository.countByTimestampAfter(yesterday);

            AuditStatistics stats = new AuditStatistics(totalLogs, uniqueUsers, recentLogs);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            System.err.println("Error fetching audit statistics: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Clear old audit logs (optional - be careful with this)
     */
    @DeleteMapping("/clear")
    public ResponseEntity<String> clearOldLogs(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beforeDate) {
        try {
            long deletedCount = logRepository.deleteByTimestampBefore(beforeDate);
            return ResponseEntity.ok("Deleted " + deletedCount + " log entries before " + beforeDate);
        } catch (Exception e) {
            System.err.println("Error clearing old logs: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Helper method to escape CSV fields
     */
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        // Replace quotes with double quotes and handle commas
        return field.replace("\"", "\"\"");
    }

    /**
     * Inner class for audit statistics
     */
    public static class AuditStatistics {
        private long totalLogs;
        private long uniqueUsers;
        private long recentLogs;

        public AuditStatistics(long totalLogs, long uniqueUsers, long recentLogs) {
            this.totalLogs = totalLogs;
            this.uniqueUsers = uniqueUsers;
            this.recentLogs = recentLogs;
        }

        // Getters
        public long getTotalLogs() { return totalLogs; }
        public long getUniqueUsers() { return uniqueUsers; }
        public long getRecentLogs() { return recentLogs; }

        // Setters
        public void setTotalLogs(long totalLogs) { this.totalLogs = totalLogs; }
        public void setUniqueUsers(long uniqueUsers) { this.uniqueUsers = uniqueUsers; }
        public void setRecentLogs(long recentLogs) { this.recentLogs = recentLogs; }
    }
}