package com.campus.radar.user.modele;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users", indexes = @Index(name = "idx_users_status", columnList = "status"))   // "user" est un mot réservé dans PostgreSQL
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "display_name", nullable = false, length = 50)
    private String displayName;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 80)
    private String filiere;

    @Column(nullable = false)
    private int niveau;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    // Code d'activation (stocké haché, vidé après activation)
    @Column(name = "activation_code_hash")
    private String activationCodeHash;

    @Column(name = "activation_code_expires_at")
    private Instant activationCodeExpiresAt;

    @Column(name = "activation_attempts", nullable = false)
    private int activationAttempts = 0;

    // Limite de nouvelles demandes par jour
    @Column(name = "resubmit_count", nullable = false)
    private int resubmitCount = 0;

    @Column(name = "resubmit_day")
    private LocalDate resubmitDay;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    // Augmenté pour invalider tous les jetons déjà émis
    @Column(name = "token_version", nullable = false)
    private int tokenVersion = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}