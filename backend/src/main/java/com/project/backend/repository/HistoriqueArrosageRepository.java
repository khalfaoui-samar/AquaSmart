package com.project.backend.repository;

import com.project.backend.entites.HistoriqueArrosage;
import com.project.backend.entites.SystemeArrosage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface HistoriqueArrosageRepository extends JpaRepository<HistoriqueArrosage, Long> {

    List<HistoriqueArrosage> findBySystemeArrosage(SystemeArrosage systemeArrosage);

    List<HistoriqueArrosage> findBySystemeArrosageId(Long systemeArrosageId);

    List<HistoriqueArrosage> findByDateArrosageBetween(Date debut, Date fin);

    List<HistoriqueArrosage> findBySystemeArrosageIdAndDateArrosageBetween(Long systemeArrosageId, Date debut, Date fin);

    List<HistoriqueArrosage> findTop10BySystemeArrosageIdOrderByDateArrosageDesc(Long systemeArrosageId);

    // User-scoped queries
    List<HistoriqueArrosage> findByUser(com.project.backend.entites.User user);

    List<HistoriqueArrosage> findByUserAndDateArrosageBetween(com.project.backend.entites.User user, Date debut, Date fin);
}
