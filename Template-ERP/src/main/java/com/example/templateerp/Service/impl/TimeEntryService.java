package com.example.templateerp.Service.impl;


import com.example.templateerp.config.security.JwtUtil;
import com.example.templateerp.dao.Entities.TimeEntry;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.TimeEntryRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public String checkIn(HttpServletRequest request) {
        User employee = getCurrentUser(request);

        Optional<TimeEntry> lastEntry = timeEntryRepository.findFirstByEmployeeAndCheckOutTimeIsNullOrderByCheckInTimeDesc(employee);
        if (lastEntry.isPresent()) {
            return "Vous êtes déjà en session depuis " + lastEntry.get().getCheckInTime();
        }

        TimeEntry timeEntry = TimeEntry.builder()
                .employee(employee)
                .checkInTime(LocalDateTime.now())
                .build();

        timeEntryRepository.save(timeEntry);
        return "Check-in effectué à " + timeEntry.getCheckInTime();
    }

    public String checkOut(HttpServletRequest request) {
        User employee = getCurrentUser(request);

        Optional<TimeEntry> lastEntry = timeEntryRepository.findFirstByEmployeeAndCheckOutTimeIsNullOrderByCheckInTimeDesc(employee);
        if (lastEntry.isEmpty()) {
            return "Aucun check-in trouvé pour effectuer un check-out.";
        }

        TimeEntry entry = lastEntry.get();
        entry.setCheckOutTime(LocalDateTime.now());

        // Calcul de la durée passée
        Duration duration = Duration.between(entry.getCheckInTime(), entry.getCheckOutTime());
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        timeEntryRepository.save(entry);

        return "Check-out effectué. Temps passé : " + hours + "h " + minutes + "min.";
    }

    private User getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    public List<String> getHistory(HttpServletRequest request) {
        User employee = getCurrentUser(request);

        List<TimeEntry> entries = timeEntryRepository.findAllByEmployeeOrderByCheckInTimeDesc(employee);

        return entries.stream()
                .map(entry -> {
                    String checkIn = entry.getCheckInTime().toString();
                    String checkOut = (entry.getCheckOutTime() != null)
                            ? entry.getCheckOutTime().toString()
                            : "En cours...";

                    String durationStr = "";
                    if (entry.getCheckOutTime() != null) {
                        Duration duration = Duration.between(entry.getCheckInTime(), entry.getCheckOutTime());
                        long hours = duration.toHours();
                        long minutes = duration.toMinutesPart();
                        durationStr = " | Temps passé : " + hours + "h " + minutes + "min";
                    }

                    return "Entrée : " + checkIn + " | Sortie : " + checkOut + durationStr;
                })
                .toList();
    }

}
