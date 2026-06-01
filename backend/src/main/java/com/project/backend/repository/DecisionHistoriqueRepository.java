package com.project.backend.repository;

import com.project.backend.entites.DecisionHistorique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DecisionHistoriqueRepository extends JpaRepository<DecisionHistorique, Long> {
    List<DecisionHistorique> findTop20ByOrderByDateDecisionDesc();
}
