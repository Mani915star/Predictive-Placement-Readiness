package com.placement.service;

import com.placement.dto.UserRegistrationDto;
import com.placement.model.Role;
import com.placement.model.User;
import com.placement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void testRegisterStudentSuccess() {
        UserRegistrationDto dto = new UserRegistrationDto("Test Student", "test@example.com", "pass123", "Computer Science");

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        User registered = userService.registerStudent(dto);

        assertNotNull(registered);
        assertEquals("Test Student", registered.getName());
        assertEquals("test@example.com", registered.getEmail());
        assertEquals("encodedPassword", registered.getPassword());
        assertEquals(Role.ROLE_STUDENT, registered.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterStudentDuplicateEmailThrowsException() {
        UserRegistrationDto dto = new UserRegistrationDto("Test Student", "existing@example.com", "pass123", "Computer Science");

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.registerStudent(dto));
        verify(userRepository, never()).save(any(User.class));
    }
}
