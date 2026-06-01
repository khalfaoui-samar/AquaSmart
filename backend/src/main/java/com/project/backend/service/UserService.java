package com.project.backend.service;

import com.project.backend.entites.User;
import com.project.backend.repository.UserRepository;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User signupUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // S'assurer que profileImg est null par défaut
        if (user.getProfileImg() == null || "default.png".equals(user.getProfileImg())) {
            user.setProfileImg(null);
        }
        if (user.getEmail() != null && (user.getUsername() == null || user.getUsername().isBlank())) {
            user.setUsername(user.getEmail());
        }
        if (user.getMemberSince() == null) {
            user.setMemberSince(LocalDate.now());
        }
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDate.now());
        }
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        // Nettoyer les images default.png pour les utilisateurs existants
        users.forEach(user -> {
            if ("default.png".equals(user.getProfileImg())) {
                user.setProfileImg(null);
            }
        });
        return users;
    }

    public User addUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // S'assurer que profileImg est null par défaut
        if (user.getProfileImg() == null || "default.png".equals(user.getProfileImg())) {
            user.setProfileImg(null);
        }
        if (user.getEmail() != null && (user.getUsername() == null || user.getUsername().isBlank())) {
            user.setUsername(user.getEmail());
        }
        if (user.getMemberSince() == null) {
            user.setMemberSince(LocalDate.now());
        }
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDate.now());
        }
        return userRepository.save(user);
    }

    public User updateUser(User user) {
        // Récupérer l'utilisateur existant
        User existingUser = userRepository.findById(user.getId()).orElse(null);

        if (existingUser != null) {
            // Mettre à jour les champs
            if (user.getFirstName() != null) existingUser.setFirstName(user.getFirstName());
            if (user.getLastName() != null) existingUser.setLastName(user.getLastName());
            if (user.getUsername() != null) existingUser.setUsername(user.getUsername());
            if (user.getEmail() != null) existingUser.setEmail(user.getEmail());

            // Gérer l'image de profil
            if (user.getProfileImg() != null && !user.getProfileImg().isEmpty()) {
                // Ne pas accepter "default.png"
                if (!"default.png".equals(user.getProfileImg())) {
                    existingUser.setProfileImg(user.getProfileImg());
                } else {
                    existingUser.setProfileImg(null);
                }
            }

            // Gérer le mot de passe
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            return userRepository.save(existingUser);
        }

        if (user.getEmail() != null && (user.getUsername() == null || user.getUsername().isBlank())) {
            user.setUsername(user.getEmail());
        }
        if (user.getMemberSince() == null) {
            user.setMemberSince(LocalDate.now());
        }
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDate.now());
        }
        if (user.getProfileImg() != null && "default.png".equals(user.getProfileImg())) {
            user.setProfileImg(null);
        }
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public User loginUser(String email, String password) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            // Nettoyer l'image avant de retourner
            if (user.getProfileImg() != null && "default.png".equals(user.getProfileImg())) {
                user.setProfileImg(null);
            }
            return user;
        }
        return null;
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    public User updateUserProfile(String email, String firstName, String lastName, String profileImg) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            if (firstName != null) user.setFirstName(firstName);
            if (lastName != null) user.setLastName(lastName);
            if (profileImg != null) user.setProfileImg(profileImg);
            return userRepository.save(user);
        }
        return null;
    }

    public void changePassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        }
    }

    public Map<LocalDate, Long> getSignupsPerDay() {
        return userRepository.findAll().stream()
                .collect(Collectors.groupingBy(User::getCreatedAt, Collectors.counting()));
    }

    public List<Map<String, Object>> getUserStatsByDay() {
        List<Object[]> results = userRepository.countUsersByDay();
        return results.stream().map((row) -> {
            Map<String, Object> map = new HashMap();
            map.put("date", row[0].toString());
            map.put("count", row[1]);
            return map;
        }).collect(Collectors.toList());
    }

    // Nouvelle méthode pour mettre à jour l'image de profil uniquement
    public User updateProfileImage(Long userId, String profileImageUrl) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            // Vérifier que l'URL est valide et n'est pas "default.png"
            if (profileImageUrl != null &&
                    !profileImageUrl.isEmpty() &&
                    !"default.png".equals(profileImageUrl)) {
                user.setProfileImg(profileImageUrl);
            } else {
                user.setProfileImg(null);
            }
            return userRepository.save(user);
        }
        return null;
    }

    // Nouvelle méthode pour obtenir un utilisateur avec image nettoyée
    public User getUserWithCleanImage(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && "default.png".equals(user.getProfileImg())) {
            user.setProfileImg(null);
        }
        return user;
    }
}
