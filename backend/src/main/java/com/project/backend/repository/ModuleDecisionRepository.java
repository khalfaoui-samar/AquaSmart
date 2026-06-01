package com.project.backend.repository;

import com.project.backend.entites.Culture;
import com.project.backend.entites.ModuleDecision;
import com.project.backend.entites.SystemeArrosage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ModuleDecisionRepository extends JpaRepository<ModuleDecision, Long> {

    List<ModuleDecision> findBySystemeArrosage(SystemeArrosage systemeArrosage);

    List<ModuleDecision> findBySystemeArrosageId(Long systemeArrosageId);

    List<ModuleDecision> findByCulture(Culture culture);

    List<ModuleDecision> findByCultureId(Long cultureId);

    List<ModuleDecision> findByDecision(String decision);

    List<ModuleDecision> findByDateDiagnosticBetween(Date debut, Date fin);

    List<ModuleDecision> findTop10BySystemeArrosageIdOrderByDateDiagnosticDesc(Long systemeArrosageId);

    ModuleDecision findFirstBySystemeArrosageIdOrderByDateDiagnosticDesc(Long systemeArrosageId);
}
