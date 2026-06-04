package com.project.backend.repository;

import com.project.backend.entites.Plante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanteRepository extends JpaRepository<Plante, Long> {

    Optional<Plante> findByNom(String nom);

    boolean existsByNom(String nom);

    List<Plante> findByCategorie(String categorie);

    List<Plante> findByNomContainingIgnoreCase(String nom);

    // User-scoped methods
    List<Plante> findByUser(com.project.backend.entites.User user);

    Optional<Plante> findByUserAndNom(com.project.backend.entites.User user, String nom);

    boolean existsByUserAndNom(com.project.backend.entites.User user, String nom);

    List<Plante> findByUserAndCategorie(com.project.backend.entites.User user, String categorie);

    List<Plante> findByUserAndNomContainingIgnoreCase(com.project.backend.entites.User user, String nom);
}
