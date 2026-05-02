package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.VehicleDto;
import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VehicleRepository;

@Service
public class VehicleService {

    private static final Logger log = LoggerFactory.getLogger(VehicleService.class);

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleService(VehicleRepository vehicleRepository, UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    public List<VehicleDto> getAllVehicles(String username) {
        log.info("Fetching all vehicles for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Vehicle> vehicles;
        if ("ROLE_ADMIN".equals(user.getRole())) {
            vehicles = vehicleRepository.findAll();
        } else {
            vehicles = vehicleRepository.findByOwner(user);
        }

        return vehicles.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public Page<VehicleDto> getAllVehiclesPaginated(String username, Pageable pageable) {
        log.info("Fetching paginated vehicles for user: {}, page: {}", username, pageable.getPageNumber());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Vehicle> vehiclePage;
        if ("ROLE_ADMIN".equals(user.getRole())) {
            vehiclePage = vehicleRepository.findAll(pageable);
        } else {
            vehiclePage = vehicleRepository.findByOwner(user, pageable);
        }

        return vehiclePage.map(this::convertToDto);
    }

    public VehicleDto getVehicleById(Long id, String username) {
        log.info("Fetching vehicle with ID: {} for user: {}", id, username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!"ROLE_ADMIN".equals(user.getRole()) && !vehicle.getOwner().getUsername().equals(username)) {
            log.warn("Unauthorized access attempt for vehicle ID: {} by user: {}", id, username);
            throw new RuntimeException("You are not authorized to view this vehicle");
        }

        return convertToDto(vehicle);
    }

    @Transactional
    public VehicleDto registerVehicle(VehicleDto vehicleDto, String username) {
        log.info("Registering new vehicle for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Vehicle vehicle = new Vehicle();
        vehicle.setMake(vehicleDto.getMake());
        vehicle.setModel(vehicleDto.getModel());
        vehicle.setVehicleYear(vehicleDto.getYear());
        vehicle.setLicensePlate(vehicleDto.getLicensePlate());
        vehicle.setOwner(user);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle registered successfully with ID: {}", savedVehicle.getId());
        return convertToDto(savedVehicle);
    }

    @Transactional
    public VehicleDto updateVehicle(Long id, VehicleDto vehicleDto, String username) {
        log.info("Updating vehicle ID: {} by user: {}", id, username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!"ROLE_ADMIN".equals(user.getRole()) && !vehicle.getOwner().getUsername().equals(username)) {
            log.warn("Unauthorized update attempt for vehicle ID: {} by user: {}", id, username);
            throw new RuntimeException("You are not authorized to update this vehicle");
        }

        vehicle.setMake(vehicleDto.getMake());
        vehicle.setModel(vehicleDto.getModel());
        vehicle.setVehicleYear(vehicleDto.getYear());
        vehicle.setLicensePlate(vehicleDto.getLicensePlate());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle ID: {} updated successfully", id);
        return convertToDto(updatedVehicle);
    }

    @Transactional
    public void deleteVehicle(Long id, String username) {
        log.info("Deleting vehicle ID: {} by user: {}", id, username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (!"ROLE_ADMIN".equals(user.getRole()) && !vehicle.getOwner().getUsername().equals(username)) {
            log.warn("Unauthorized delete attempt for vehicle ID: {} by user: {}", id, username);
            throw new RuntimeException("You are not authorized to delete this vehicle");
        }

        vehicleRepository.delete(vehicle);
        log.info("Vehicle ID: {} deleted successfully", id);
    }

    private VehicleDto convertToDto(Vehicle vehicle) {
        VehicleDto dto = new VehicleDto();
        dto.setId(vehicle.getId());
        dto.setMake(vehicle.getMake());
        dto.setModel(vehicle.getModel());
        dto.setYear(vehicle.getVehicleYear());
        dto.setLicensePlate(vehicle.getLicensePlate());
        dto.setOwnerUsername(vehicle.getOwner().getUsername());
        return dto;
    }
}
