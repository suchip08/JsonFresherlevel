package com.example.demo.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.VehicleDto;
import com.example.demo.service.VehicleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicle Management", description = "Endpoints for managing vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    @Operation(summary = "Get all vehicles (paginated)", description = "Returns a paginated list of vehicles. Users see their own, admins see all.")
    public ResponseEntity<ApiResponse<Page<VehicleDto>>> getAllVehicles(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            Authentication authentication) {
        Page<VehicleDto> vehicles = vehicleService.getAllVehiclesPaginated(authentication.getName(), pageable);
        return ResponseEntity.ok(ApiResponse.success(vehicles, "Vehicles retrieved successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vehicle by ID", description = "Returns a single vehicle if authorized")
    public ResponseEntity<ApiResponse<VehicleDto>> getVehicleById(@PathVariable Long id, Authentication authentication) {
        VehicleDto vehicle = vehicleService.getVehicleById(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(vehicle, "Vehicle retrieved successfully"));
    }

    @PostMapping
    @Operation(summary = "Register a new vehicle", description = "Creates a new vehicle and assigns it to the current user")
    public ResponseEntity<ApiResponse<VehicleDto>> registerVehicle(@Valid @RequestBody VehicleDto vehicleDto, Authentication authentication) {
        VehicleDto savedVehicle = vehicleService.registerVehicle(vehicleDto, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(savedVehicle, "Vehicle registered successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update vehicle details", description = "Updates an existing vehicle if authorized")
    public ResponseEntity<ApiResponse<VehicleDto>> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleDto vehicleDto, Authentication authentication) {
        VehicleDto updatedVehicle = vehicleService.updateVehicle(id, vehicleDto, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(updatedVehicle, "Vehicle updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vehicle", description = "Deletes a vehicle if authorized")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(@PathVariable Long id, Authentication authentication) {
        vehicleService.deleteVehicle(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Vehicle deleted successfully"));
    }
}
