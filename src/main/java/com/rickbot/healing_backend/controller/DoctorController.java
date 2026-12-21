package com.rickbot.healing_backend.controller;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rickbot.healing_backend.dto.DoctorRequestDto;
import com.rickbot.healing_backend.dto.DoctorResponseDto;
import com.rickbot.healing_backend.entity.Doctor;
import com.rickbot.healing_backend.mapper.DoctorMapper;
import com.rickbot.healing_backend.service.DoctorService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class DoctorController {
    private final DoctorService doctorService;
    private final DoctorMapper doctorMapper;

    @GetMapping("/api/doctors")
    public List<DoctorResponseDto> getDoctors(
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusKm
    ) {
        return doctorService.findDoctors(specialization, latitude, longitude, radiusKm);
    }

    @GetMapping("/api/doctors/{id}")
    public ResponseEntity<DoctorResponseDto> getDoctorById(@PathVariable UUID id) {
        try {
            DoctorResponseDto dto = doctorService.getDoctorProfile(id);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            throw ex;
        }
    }

    @PutMapping("/api/doctors/{id}")
    public ResponseEntity<DoctorResponseDto> updateDoctor(
            @PathVariable UUID id,
            @RequestBody DoctorRequestDto doctorDto,
            Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }
        DoctorResponseDto updatedDoctor = doctorService.updateDoctorDetails(id, doctorDto);
        return ResponseEntity.ok(updatedDoctor);
    }

    @GetMapping("/api/doctors/me")
    public ResponseEntity<DoctorResponseDto> getMyProfile(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Doctor doctor = doctorService.findByEmail(principal.getName());
        if (doctor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        DoctorResponseDto dto = doctorMapper.toDto(doctor);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/api/doctors/me")
    public ResponseEntity<DoctorResponseDto> updateMyProfile(
            Principal principal,
            @RequestBody DoctorRequestDto requestDto) {
        Doctor doctor = doctorService.findByEmail(principal.getName());
        if (doctor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        DoctorResponseDto updated = doctorService.updateDoctor(doctor.getId(), requestDto);
        return ResponseEntity.ok(updated);
    }
}
