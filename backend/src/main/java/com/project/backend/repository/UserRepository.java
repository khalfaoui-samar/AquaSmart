package com.project.backend.repository;

import com.project.backend.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByFirebaseUid(String firebaseUid);

    boolean existsByEmail(String email);

    boolean existsByFirebaseUid(String firebaseUid);

    @Query("SELECT FUNCTION('DATE', u.createdAt) as date, COUNT(u) FROM User u GROUP BY FUNCTION('DATE', u.createdAt) ORDER BY date")
    List<Object[]> countUsersByDay();
}