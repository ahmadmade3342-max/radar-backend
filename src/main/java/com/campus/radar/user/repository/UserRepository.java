package com.campus.radar.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByStatus(AccountStatus status);
}