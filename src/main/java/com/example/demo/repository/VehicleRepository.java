package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.demo.entity.Vehicle;
import com.example.demo.entity.User;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByOwner(User owner);
    Page<Vehicle> findByOwner(User owner, Pageable pageable);
    Optional<Vehicle> findByLicensePlate(String licensePlate);
}
