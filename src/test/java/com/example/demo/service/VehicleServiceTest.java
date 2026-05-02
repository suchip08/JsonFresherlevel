package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.VehicleDto;
import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private User testUser;
    private Vehicle testVehicle;
    private VehicleDto testVehicleDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setRole("ROLE_USER");

        testVehicle = new Vehicle();
        testVehicle.setId(1L);
        testVehicle.setMake("Tesla");
        testVehicle.setModel("Model 3");
        testVehicle.setVehicleYear(2022);
        testVehicle.setLicensePlate("TES-123");
        testVehicle.setOwner(testUser);

        testVehicleDto = new VehicleDto();
        testVehicleDto.setMake("Tesla");
        testVehicleDto.setModel("Model 3");
        testVehicleDto.setYear(2022);
        testVehicleDto.setLicensePlate("TES-123");
    }

    @Test
    void registerVehicle_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(testVehicle);

        VehicleDto savedVehicle = vehicleService.registerVehicle(testVehicleDto, "testuser");

        assertNotNull(savedVehicle);
        assertEquals("Tesla", savedVehicle.getMake());
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    void getVehicleById_UnauthorizedUser_ThrowsException() {
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        testVehicle.setOwner(otherUser);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(testVehicle));

        assertThrows(RuntimeException.class, () -> {
            vehicleService.getVehicleById(1L, "testuser");
        });
    }

    @Test
    void deleteVehicle_Admin_Success() {
        testUser.setRole("ROLE_ADMIN");
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        testVehicle.setOwner(otherUser);

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(testVehicle));

        vehicleService.deleteVehicle(1L, "admin");

        verify(vehicleRepository, times(1)).delete(testVehicle);
    }
}
