package com.project.backend.repository;

import com.project.backend.entites.ManualWateringSchedule;
import com.project.backend.entites.Plante;
import com.project.backend.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ManualWateringScheduleRepository extends JpaRepository<ManualWateringSchedule, Long> {
    List<ManualWateringSchedule> findByUserAndStatusInOrderByScheduledAtAsc(User user, List<ManualWateringSchedule.Status> statuses);

    Optional<ManualWateringSchedule> findTopByUserAndPlanteAndStatusInOrderByScheduledAtDesc(
            User user,
            Plante plante,
            List<ManualWateringSchedule.Status> statuses
    );

    List<ManualWateringSchedule> findByStatusAndScheduledAtLessThanEqual(ManualWateringSchedule.Status status, LocalDateTime now);

    List<ManualWateringSchedule> findByStatusAndStopAtLessThanEqual(ManualWateringSchedule.Status status, LocalDateTime now);

    void deleteByPlante(Plante plante);
}

