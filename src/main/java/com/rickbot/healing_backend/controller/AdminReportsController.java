package com.rickbot.healing_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportsController {

    // Placeholders: the admin frontend calls these, real report data is not implemented yet.

    @GetMapping("/bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getBookingStats(@RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        List<Object> empty = List.of();
        return ResponseEntity.ok(Map.of("data", empty));
    }

    @GetMapping("/doctors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getDoctorStats() {
        List<Object> empty = List.of();
        return ResponseEntity.ok(Map.of("data", empty));
    }
}
