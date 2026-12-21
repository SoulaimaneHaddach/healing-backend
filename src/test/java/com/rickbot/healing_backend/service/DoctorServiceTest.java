package com.rickbot.healing_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rickbot.healing_backend.dto.DoctorRequestDto;
import com.rickbot.healing_backend.dto.DoctorResponseDto;
import com.rickbot.healing_backend.entity.Doctor;
import com.rickbot.healing_backend.entity.Location;
import com.rickbot.healing_backend.mapper.DoctorMapper;
import com.rickbot.healing_backend.repository.DoctorRepo;

@ExtendWith(MockitoExtension.class)
public class DoctorServiceTest {

    @Mock
    private DoctorRepo doctorRepo;

    @Mock
    private DoctorMapper doctorMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DoctorService doctorService;

    private Doctor doctor;
    private DoctorRequestDto requestDto;
    private DoctorResponseDto responseDto;
    private Location location;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        doctorId = UUID.randomUUID();

        location = new Location();
        location.setLatitude(33.5731);
        location.setLongitude(-7.5898);
        location.setAddress("Test Address");

        doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setName("Dr. Test");
        doctor.setEmail("test@example.com");
        doctor.setSpecialization("General");
        doctor.setLocation(location);
        doctor.setRating(4.5);
        doctor.setReviewsCount(100);

        requestDto = new DoctorRequestDto();
        requestDto.setName("Dr. Test Updated");
        requestDto.setEmail("test@example.com");
        requestDto.setSpecialization("Specialist");
        requestDto.setLocation(location);

        responseDto = new DoctorResponseDto();
        responseDto.setId(doctorId);
        responseDto.setName("Dr. Test");
        responseDto.setEmail("test@example.com");
        responseDto.setSpecialization("General");
        responseDto.setLocation(location);
    }

    @Test
    void findDoctors_WithNoSpecialization_ShouldReturnAllDoctors() {
        List<Doctor> doctors = Arrays.asList(doctor);
        when(doctorRepo.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(new org.springframework.data.domain.PageImpl<>(doctors));
        when(doctorMapper.toDto(any(Doctor.class))).thenReturn(responseDto);

    List<DoctorResponseDto> result = doctorService.findDoctors(null, null, null, null);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        verify(doctorRepo).findAll(any(org.springframework.data.domain.Pageable.class));
        verify(doctorMapper).toDto(doctor);
    }

    @Test
    void updateDoctorDetails_WhenDoctorExists_ShouldUpdateDoctor() {
        when(doctorRepo.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(doctorRepo.save(any(Doctor.class))).thenReturn(doctor);
        when(doctorMapper.toDto(any(Doctor.class))).thenReturn(responseDto);

        DoctorResponseDto result = doctorService.updateDoctorDetails(doctorId, requestDto);

        assertNotNull(result);
        assertEquals(doctorId, result.getId());

        verify(doctorRepo).findById(doctorId);
        verify(doctorMapper).updateEntityFromDto(requestDto, doctor);
        verify(doctorRepo).save(doctor);
        verify(doctorMapper).toDto(doctor);
    }

    @Test
    void updateDoctorDetails_WhenDoctorDoesNotExist_ShouldThrowException() {
        when(doctorRepo.findById(doctorId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> doctorService.updateDoctorDetails(doctorId, requestDto),
            "Doctor not found with id: " + doctorId);

        verify(doctorRepo).findById(doctorId);
        verify(doctorRepo, never()).save(any());
    }

    @Test
    void getDoctorProfile_WhenDoctorExists_ShouldReturnDoctorProfile() {
        when(doctorRepo.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(doctorMapper.toDto(doctor)).thenReturn(responseDto);

        DoctorResponseDto result = doctorService.getDoctorProfile(doctorId);

        assertNotNull(result);
        assertEquals(doctorId, result.getId());
        assertEquals(doctor.getName(), result.getName());
        assertEquals(doctor.getEmail(), result.getEmail());

        verify(doctorRepo).findById(doctorId);
        verify(doctorMapper).toDto(doctor);
    }

    @Test
    void getDoctorProfile_WhenDoctorDoesNotExist_ShouldThrowException() {
        when(doctorRepo.findById(doctorId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> doctorService.getDoctorProfile(doctorId),
            "Doctor not found");

        verify(doctorRepo).findById(doctorId);
        verify(doctorMapper, never()).toDto(any());
    }
}