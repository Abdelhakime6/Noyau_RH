package com.example.templateerp.Service.impl;

import com.example.templateerp.dao.Entities.Log;
import com.example.templateerp.dao.repositories.LogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
@Service
public class LogService {

    @Autowired
    private LogRepository repo;

    private String getCurrentUsername() {
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        }
        return "SYSTEM";
    }

    public void log(String action, String details) {
        String username = getCurrentUsername();

        Log log = new Log();
        log.setAction(action);
        log.setUsername(username);
        log.setDetails(details);
        log.setTimestamp(LocalDateTime.now());

        repo.save(log);
    }
}
