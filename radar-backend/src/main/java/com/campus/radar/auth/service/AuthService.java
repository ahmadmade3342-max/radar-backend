package com.campus.radar.auth.service;

import com.campus.radar.auth.dto.AuthResponse;
import com.campus.radar.auth.dto.ActivationRequest;
import com.campus.radar.auth.dto.AccountStatusRequest;
import com.campus.radar.auth.dto.ChangePasswordRequest;
import com.campus.radar.auth.dto.LoginRequest;
import com.campus.radar.auth.dto.RegisterRequest;
import com.campus.radar.auth.exception.InvalidActivationCodeException;
import com.campus.radar.user.dto.UserResponse;
import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.User;
import com.campus.radar.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    @Value("${radar.mail.from}")
    private String mailFrom;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String passwordHash = passwordEncoder.encode(request.password());

        User user = userService.registerStudent(
                request.email(),
                request.displayName(),
                passwordHash,
                request.filiere(),
                request.niveau()
        );

        return UserResponse.from(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userService.findByEmail(request.email())
                .orElseThrow(() ->
                        new BadCredentialsException("Identifiants invalides ou compte non actif.")
                );

        boolean passwordIsValid =
                passwordEncoder.matches(request.password(), user.getPasswordHash());

        if (!passwordIsValid || user.getStatus() != AccountStatus.ACTIVE) {
            throw new BadCredentialsException(
                    "Identifiants invalides ou compte non actif."
            );
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                UserResponse.from(user)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse requestStatus(AccountStatusRequest request) {
        User user = userService.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Identifiants invalides.");
        }
        return UserResponse.from(user);
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("Session invalide."));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Mot de passe actuel incorrect.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userService.save(user);
    }

    @Transactional
    public void sendActivationCode(UUID userId) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));

        if (user.getStatus() != AccountStatus.APPROVED) {
            throw new IllegalStateException(
                    "Le compte doit être approuvé avant l'envoi du code."
            );
        }

        String code = String.format(
                Locale.ROOT,
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        user.setActivationCodeHash(passwordEncoder.encode(code));
        user.setActivationCodeExpiresAt(Instant.now().plusSeconds(48 * 60 * 60));
        user.setActivationAttempts(0);
        userService.save(user);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject("Activation de votre compte Radar");
        message.setText(
                "Votre code d'activation est : " + code
                        + "\nIl expire dans 48 heures."
        );

        mailSender.send(message);
    }

    @Transactional(noRollbackFor = InvalidActivationCodeException.class)
    public UserResponse activate(ActivationRequest request) {
    User user = userService.findByEmail(request.email())
            .orElseThrow(InvalidActivationCodeException::new);

    Instant now = Instant.now();

    if (user.getStatus() != AccountStatus.APPROVED
            || user.getActivationCodeHash() == null
            || user.getActivationCodeExpiresAt() == null
            || !user.getActivationCodeExpiresAt().isAfter(now)
            || user.getActivationAttempts() >= 5) {
        throw new InvalidActivationCodeException();
    }

    if (!passwordEncoder.matches(
            request.code(),
            user.getActivationCodeHash()
    )) {
        user.setActivationAttempts(user.getActivationAttempts() + 1);
        userService.save(user);
        throw new InvalidActivationCodeException();
    }

    user.setStatus(AccountStatus.ACTIVE);
    user.setActivationCodeHash(null);
    user.setActivationCodeExpiresAt(null);
    user.setActivationAttempts(0);

    return UserResponse.from(userService.save(user));
    }
}
