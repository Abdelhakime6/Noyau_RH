package com.example.templateerp.Controllers;


import com.example.templateerp.Service.impl.TimeEntryService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasAuthority('POINTAGE_ACCESS')")
@RequestMapping("/api/time")
@RequiredArgsConstructor
public class TimeEntryController {

    private final TimeEntryService timeEntryService;

    @PostMapping("/checkin")
    public String checkIn(HttpServletRequest request) {
        return timeEntryService.checkIn(request);
    }

    @PostMapping("/checkout")
    public String checkOut(HttpServletRequest request) {
        return timeEntryService.checkOut(request);
    }

    @GetMapping("/history")
    public List<String> getHistory(HttpServletRequest request) {
        return timeEntryService.getHistory(request);
    }

}