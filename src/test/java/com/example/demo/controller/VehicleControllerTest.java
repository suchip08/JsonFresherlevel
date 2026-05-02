package com.example.demo.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.dto.VehicleDto;
import com.example.demo.service.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService vehicleService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void getAllVehicles_ReturnsPaginatedList() throws Exception {
        VehicleDto dto = new VehicleDto();
        dto.setMake("Honda");
        
        when(vehicleService.getAllVehiclesPaginated(any(), any()))
                .thenReturn(new PageImpl<>(Collections.singletonList(dto)));

        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Vehicles retrieved successfully"))
                .andExpect(jsonPath("$.data.content[0].make").value("Honda"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void registerVehicle_ReturnsSavedVehicle() throws Exception {
        VehicleDto inputDto = new VehicleDto();
        inputDto.setMake("Toyota");
        inputDto.setModel("Corolla");
        inputDto.setYear(2023);
        inputDto.setLicensePlate("TY-888");

        when(vehicleService.registerVehicle(any(), any())).thenReturn(inputDto);

        mockMvc.perform(post("/api/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.make").value("Toyota"));
    }

    @Test
    void getAllVehicles_Unauthenticated_Returns403() throws Exception {
        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isForbidden());
    }
}
