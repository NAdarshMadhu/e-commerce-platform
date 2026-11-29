package com.klu.user_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klu.user_service.entity.User;
import com.klu.user_service.repository.UserRepository;
import com.klu.user_service.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_encodesPasswordAndDefaultsRoleToCustomer() {
        User user = new User("ravi", "ravi@shop.com", "plain123", null);
        when(passwordEncoder.encode("plain123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = authService.register(user);

        assertEquals("ENCODED", result.getPassword());
        assertEquals("CUSTOMER", result.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void register_blankRole_defaultsToCustomer() {
        User user = new User("ravi", "ravi@shop.com", "plain123", "   ");
        when(passwordEncoder.encode("plain123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = authService.register(user);

        assertEquals("CUSTOMER", result.getRole());
    }

    @Test
    void register_existingRole_isKept() {
        User user = new User("sita", "sita@shop.com", "plain123", "VENDOR");
        when(passwordEncoder.encode("plain123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = authService.register(user);

        assertEquals("VENDOR", result.getRole());
    }

    @Test
    void login_validCredentials_returnsToken() {
        User stored = new User("ravi", "ravi@shop.com", "ENCODED", "CUSTOMER");
        when(userRepository.findByEmail("ravi@shop.com")).thenReturn(Optional.of(stored));
        when(passwordEncoder.matches("plain123", "ENCODED")).thenReturn(true);
        when(jwtService.generateToken(anyString(), anyString())).thenReturn("fake.jwt.token");

        String token = authService.login("ravi@shop.com", "plain123");

        assertEquals("fake.jwt.token", token);
    }

    @Test
    void login_unknownEmail_throwsAndNeverTouchesPasswordOrToken() {
        when(userRepository.findByEmail("nobody@shop.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login("nobody@shop.com", "plain123"));

        assertEquals("Invalid email or password", ex.getMessage());
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void login_wrongPassword_throwsAndNoTokenIssued() {
        User stored = new User("ravi", "ravi@shop.com", "ENCODED", "CUSTOMER");
        when(userRepository.findByEmail("ravi@shop.com")).thenReturn(Optional.of(stored));
        when(passwordEncoder.matches("wrong", "ENCODED")).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> authService.login("ravi@shop.com", "wrong"));

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }
}