package com.project.backend.repository;

import com.project.backend.entites.DonneesMeteo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface DonneesMeteoRepository extends JpaRepository<DonneesMeteo, Long> {

    List<DonneesMeteo> findByDatePrevisionBetween(Date debut, Date fin);

    List<DonneesMeteo> findByPluiePrevue(boolean pluiePrevue);

    List<DonneesMeteo> findByTemperatureGreaterThan(float temperature);

    List<DonneesMeteo> findByHumiditeAirGreaterThan(float humidite);

    DonneesMeteo findFirstByOrderByDatePrevisionDesc();
}
