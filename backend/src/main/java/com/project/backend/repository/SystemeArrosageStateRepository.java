package com.project.backend.repository;

import com.project.backend.entites.SystemeArrosageState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemeArrosageStateRepository extends JpaRepository<SystemeArrosageState, Long> {
    
    Optional<SystemeArrosageState> findByDeviceId(String deviceId);
}
