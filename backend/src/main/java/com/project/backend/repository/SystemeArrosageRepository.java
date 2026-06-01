package com.project.backend.repository;

import com.project.backend.entites.Culture;
import com.project.backend.entites.SystemeArrosage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemeArrosageRepository extends JpaRepository<SystemeArrosage, Long> {

    Optional<SystemeArrosage> findByIdSysteme(String idSysteme);

    List<SystemeArrosage> findByCulture(Culture culture);

    List<SystemeArrosage> findByModeActif(String modeActif);

    List<SystemeArrosage> findByPompeActive(boolean pompeActive);

    boolean existsByIdSysteme(String idSysteme);
}
