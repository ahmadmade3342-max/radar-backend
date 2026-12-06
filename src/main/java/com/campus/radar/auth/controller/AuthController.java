package com.campus.radar.auth.controller;

import com.campus.radar.auth.dto.RegisterRequest;
import com.campus.radar.auth.service.AuthService;
import com.campus.radar.user.dto.UserResponse;
import com.campus.radar.auth.dto.ActivationRequest;
import com.campus.radar.auth.dto.AccountStatusRequest;
import com.campus.radar.auth.dto.AuthResponse;
import com.campus.radar.auth.dto.LoginRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/login")
public ResponseEntity<AuthResponse> login(
        @Valid @RequestBody LoginRequest request
) {
    return ResponseEntity.ok(authService.login(request));
}
  @PostMapping("/activate")
  public ResponseEntity<UserResponse> activate(
        @Valid @RequestBody ActivationRequest request
) {
    return ResponseEntity.ok(authService.activate(request));
}

    @PostMapping("/status")
    public ResponseEntity<UserResponse> requestStatus(
            @Valid @RequestBody AccountStatusRequest request
    ) {
        return ResponseEntity.ok(authService.requestStatus(request));
    }
  
}
