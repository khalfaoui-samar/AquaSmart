package com.project.backend.repository;

import com.project.backend.entites.PlanArrosageAccepte;
import com.project.backend.entites.Plante;
import com.project.backend.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanArrosageAccepteRepository extends JpaRepository<PlanArrosageAccepte, Long> {

    List<PlanArrosageAccepte> findByUser(User user);

    List<PlanArrosageAccepte> findByUserAndActifTrue(User user);

    Optional<PlanArrosageAccepte> findByUserAndPlante(User user, Plante plante);

    Optional<PlanArrosageAccepte> findByUserAndPlanteAndActifTrue(User user, Plante plante);

    boolean existsByUserAndPlanteAndActifTrue(User user, Plante plante);

    void deleteByUserAndPlante(User user, Plante plante);

    List<PlanArrosageAccepte> findByPlante(Plante plante);

    void deleteByPlante(Plante plante);

    List<PlanArrosageAccepte> findByActifTrueAndProchainArrosageBefore(java.time.LocalDateTime now);
}
