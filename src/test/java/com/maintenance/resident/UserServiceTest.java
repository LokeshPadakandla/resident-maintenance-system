
package com.maintenance.resident;

import com.maintenance.resident.config.JwtService;
import com.maintenance.resident.dto.LoginResponseDTO;
import com.maintenance.resident.dto.UserResponseDTO;
import com.maintenance.resident.entity.User;
import com.maintenance.resident.entity.UserRole;
import com.maintenance.resident.repository.UserRepository;
import com.maintenance.resident.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    // Test 1: Successful registration
    @Test
    void testRegisterUserSuccessfully() {

        User user = new User();
        user.setName("Test Resident");
        user.setEmail("resident@gmail.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("resident@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(user))
                .thenReturn(user);

        UserResponseDTO result = userService.registerUser(user);

        assertNotNull(result);
        assertEquals("resident@gmail.com", result.getEmail());
        assertEquals(UserRole.RESIDENT.name(), result.getRole());
        assertEquals("encodedPassword", user.getPassword());

        verify(userRepository).save(user);
    }

    // Test 2: Registration with existing email
    @Test
    void testRegisterUserWithExistingEmail() {

        User user = new User();
        user.setEmail("resident@gmail.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("resident@gmail.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(user)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(userRepository, never()).save(any(User.class));
    }

    // Test 3: Successful login
    @Test
    void testLoginUserSuccessfully() {

        User user = new User();
        user.setName("Test Resident");
        user.setEmail("resident@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole(UserRole.RESIDENT);

        when(userRepository.findByEmail("resident@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("resident@gmail.com"))
                .thenReturn("test-jwt-token");

        LoginResponseDTO result = userService.loginUser(
                "resident@gmail.com",
                "password123"
        );

        assertNotNull(result);
        assertEquals("resident@gmail.com", result.getEmail());
        assertEquals("test-jwt-token", result.getToken());

        verify(jwtService).generateToken("resident@gmail.com");
    }

    // Test 4: Login with incorrect password
    @Test
    void testLoginWithIncorrectPassword() {

        User user = new User();
        user.setEmail("resident@gmail.com");
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("resident@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "encodedPassword"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.loginUser(
                        "resident@gmail.com",
                        "wrongPassword"
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verify(jwtService, never()).generateToken(anyString());
    }

    // Test 5: Login with unknown email
    @Test
    void testLoginWithUnknownEmail() {

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.loginUser(
                        "unknown@gmail.com",
                        "password123"
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verify(passwordEncoder, never())
                .matches(anyString(), anyString());
    }
}
