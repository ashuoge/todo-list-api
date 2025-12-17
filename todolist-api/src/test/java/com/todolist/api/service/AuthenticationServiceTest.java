package com.todolist.api.service;

import com.todolist.api.dto.JwtResponseDTO;
import com.todolist.api.dto.LoginRequestDTO;
import com.todolist.api.dto.RegisterRequestDTO;
import com.todolist.api.dto.UserDTO;
import com.todolist.api.model.Role;
import com.todolist.api.model.User;
import com.todolist.api.repository.UserRepository;
import com.todolist.api.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.mockito.Mockito.mock;
import java.util.ArrayList;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;


    @BeforeEach
    void setUp() {
        when(jwtUtils.generateJwtToken(any(Authentication.class))).thenReturn("test-jwt-token");
        when(jwtUtils.getUserNameFromJwtToken(anyString())).thenReturn("testuser");
    }

    // Create a real Authentication object for testing
    private Authentication createAuthentication() {
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "testuser",
                "password",
                new ArrayList<>()
        );
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }

    private final RegisterRequestDTO registerRequest = RegisterRequestDTO.builder()
            .username("testuser")
            .email("test@example.com")
            .password("password123")
            .build();

    private final LoginRequestDTO loginRequest = LoginRequestDTO.builder()
            .username("testuser")
            .password("password123")
            .build();

    private final User mockUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .password("encodedPassword123")
            .role(Role.USER)
            .build();

    @Test
    void testRegisterUser_Success() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // Act
        UserDTO result = authenticationService.register(registerRequest);

        // Assert
        assertNotNull(result);
        assertEquals(registerRequest.getUsername(), result.getUsername());
        assertEquals(registerRequest.getEmail(), result.getEmail());
        assertEquals(Role.USER, result.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUser_UsernameAlreadyExists() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authenticationService.register(registerRequest);
        });

        assertEquals("Username is already taken", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_EmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            authenticationService.register(registerRequest);
        });

        assertEquals("Email is already in use", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() {
        // Arrange
        // Create an Authentication object that returns our mockUser as principal
        Authentication realAuthentication = new UsernamePasswordAuthenticationToken(
                mockUser, // Principal is our mockUser
                null,
                new ArrayList<>()
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(realAuthentication);

        // Act
        JwtResponseDTO result = authenticationService.login(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("test-jwt-token", result.getToken());
        assertEquals(mockUser.getId(), result.getId());
        assertEquals(mockUser.getUsername(), result.getUsername());
        assertEquals(mockUser.getEmail(), result.getEmail());
        assertEquals(mockUser.getRole().name(), result.getRole());
    }

    @Test
    void testLogin_InvalidCredentials() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Bad credentials"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authenticationService.login(loginRequest);
        });

        assertNotNull(exception);
    }
}