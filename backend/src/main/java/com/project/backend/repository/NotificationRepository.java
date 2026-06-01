package com.project.backend.repository;

import com.project.backend.entites.Notification;
import com.project.backend.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUser(User user);

    List<Notification> findByUserId(Long userId);

    List<Notification> findByUserIdAndLu(Long userId, boolean lu);

    List<Notification> findByType(String type);

    List<Notification> findByUserIdAndType(Long userId, String type);

    List<Notification> findByDateEnvoiBetween(Date debut, Date fin);

    long countByUserIdAndLu(Long userId, boolean lu);

    List<Notification> findTop20ByUserIdOrderByDateEnvoiDesc(Long userId);
}
