package com.project.backend.repository;

import com.project.backend.entites.Culture;
import com.project.backend.entites.Plante;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CultureRepository extends JpaRepository<Culture, Long> {

    Optional<Culture> findByTypeCulture(String typeCulture);

    Optional<Culture> findByNomPlante(String nomPlante);





    List<Culture> findByTypeCultureContainingIgnoreCase(String typeCulture);

    boolean existsByTypeCulture(String typeCulture);
}
