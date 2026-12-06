package com.campus.radar.user.service;

import com.campus.radar.user.exception.EmailAlreadyUsedException;
import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.Role;
import com.campus.radar.user.modele.User;
import com.campus.radar.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createStudent_setsStudentRoleAndPendingStatus() {
        when(userRepository.existsByEmail("ali@univ.tn")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User user = userService.createStudent("  ALI@univ.tn ", "Ali", "hash", "GLSI", 3);

        assertEquals("ali@univ.tn", user.getEmail());
        assertEquals(Role.STUDENT, user.getRole());
        assertEquals(AccountStatus.PENDING, user.getStatus());
        assertEquals("hash", user.getPasswordHash());
    }

    @Test
    void createStudent_throwsWhenEmailAlreadyUsed() {
        when(userRepository.existsByEmail("ali@univ.tn")).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class,
                () -> userService.createStudent("ali@univ.tn", "Ali", "hash", "GLSI", 3));

        verify(userRepository, never()).save(any());
    }

    @Test
    void findByEmail_normalizesEmailBeforeSearching() {
        when(userRepository.findByEmail("ali@univ.tn")).thenReturn(Optional.of(new User()));

        assertTrue(userService.findByEmail(" Ali@Univ.tn ").isPresent());
    }
}