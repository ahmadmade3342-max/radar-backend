package com.campus.radar.user.service;

import com.campus.radar.user.exception.EmailAlreadyUsedException;
import com.campus.radar.user.exception.ResubmissionLimitException;
import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.Role;
import com.campus.radar.user.modele.User;
import com.campus.radar.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(normalize(email));
    }

    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    public List<User> findByStatus(AccountStatus status) {
        return userRepository.findByStatus(status);
    }

    @Transactional
    public User createInitialAdmin(String email, String displayName, String passwordHash) {
        String normalizedEmail = normalize(email);
        if (userRepository.existsByEmail(normalizedEmail)) {
            return userRepository.findByEmail(normalizedEmail).orElseThrow();
        }

        User admin = new User();
        admin.setEmail(normalizedEmail);
        admin.setDisplayName(displayName.trim());
        admin.setPasswordHash(passwordHash);
        admin.setFiliere("Administration");
        admin.setNiveau(1);
        admin.setRole(Role.ADMIN);
        admin.setStatus(AccountStatus.ACTIVE);
        return userRepository.save(admin);
    }

    @Transactional
    public User createStudent(String email, String displayName, String passwordHash,
                              String filiere, int niveau) {
        String normalizedEmail = normalize(email);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyUsedException(normalizedEmail);
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setDisplayName(displayName.trim());
        user.setPasswordHash(passwordHash);
        user.setFiliere(filiere.trim());
        user.setNiveau(niveau);
        user.setRole(Role.STUDENT);
        user.setStatus(AccountStatus.PENDING);

        return userRepository.save(user);
    }

    @Transactional
    public User registerStudent(String email, String displayName, String passwordHash,
                                String filiere, int niveau) {
        String normalizedEmail = normalize(email);
        Optional<User> existing = userRepository.findByEmail(normalizedEmail);

        if (existing.isEmpty()) {
            return createStudent(normalizedEmail, displayName, passwordHash, filiere, niveau);
        }

        User user = existing.get();
        if (user.getRole() != Role.STUDENT || user.getStatus() != AccountStatus.REJECTED) {
            throw new EmailAlreadyUsedException(normalizedEmail);
        }

        LocalDate todayUtc = LocalDate.now(ZoneOffset.UTC);
        int requestsToday = todayUtc.equals(user.getResubmitDay())
                ? user.getResubmitCount()
                : 0;
        if (requestsToday >= 3) {
            throw new ResubmissionLimitException();
        }

        user.setDisplayName(displayName.trim());
        user.setPasswordHash(passwordHash);
        user.setFiliere(filiere.trim());
        user.setNiveau(niveau);
        user.setStatus(AccountStatus.PENDING);
        user.setRejectionReason(null);
        user.setActivationCodeHash(null);
        user.setActivationCodeExpiresAt(null);
        user.setActivationAttempts(0);
        user.setResubmitDay(todayUtc);
        user.setResubmitCount(requestsToday + 1);
        user.setTokenVersion(user.getTokenVersion() + 1);

        return userRepository.save(user);
    }

    @Transactional
    public User save(User user) {
     return userRepository.save(user);
}

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
