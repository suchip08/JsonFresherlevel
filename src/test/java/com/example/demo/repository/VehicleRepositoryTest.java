package com.example.demo.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.entity.User;
import com.example.demo.entity.Vehicle;

@DataJpaTest
@ActiveProfiles("test")
public class VehicleRepositoryTest {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByOwner_ReturnsUserVehicles() {
        // Given
        User user = new User();
        user.setUsername("dbuser");
        user.setPassword("pass");
        user.setRole("ROLE_USER");
        userRepository.save(user);

        Vehicle v1 = new Vehicle("BMW", "X5", 2021, "BMW-101", user);
        Vehicle v2 = new Vehicle("Audi", "A4", 2022, "AUD-202", user);
        vehicleRepository.save(v1);
        vehicleRepository.save(v2);

        // When
        List<Vehicle> found = vehicleRepository.findByOwner(user);

        // Then
        assertEquals(2, found.size());
        assertTrue(found.stream().anyMatch(v -> v.getLicensePlate().equals("BMW-101")));
    }

    @Test
    void findByLicensePlate_ReturnsVehicle() {
        User user = new User();
        user.setUsername("plateuser");
        user.setPassword("pass");
        user.setRole("ROLE_USER");
        userRepository.save(user);

        Vehicle v = new Vehicle("Ford", "F150", 2020, "FORD-77", user);
        vehicleRepository.save(v);

        assertTrue(vehicleRepository.findByLicensePlate("FORD-77").isPresent());
        assertFalse(vehicleRepository.findByLicensePlate("UNKNOWN").isPresent());
    }
}
