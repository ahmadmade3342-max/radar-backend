package com.campus.radar.config;

import com.campus.radar.user.modele.Role;
import com.campus.radar.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Value("${radar.bootstrap-admin.email:}")
    private String email;

    @Value("${radar.bootstrap-admin.display-name:Radar Admin}")
    private String displayName;

    @Value("${radar.bootstrap-admin.password:}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }

        userService.findByEmail(email).ifPresentOrElse(existing -> {
            if (existing.getRole() != Role.ADMIN) {
                throw new IllegalStateException(
                        "L'e-mail de bootstrap existe déjà pour un compte non-admin."
                );
            }
        }, () -> userService.createInitialAdmin(
                email,
                displayName,
                passwordEncoder.encode(password)
        ));
    }
}
