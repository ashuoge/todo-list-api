package com.todolist.api.service;

import com.todolist.api.dto.JwtResponseDTO;
import com.todolist.api.dto.LoginRequestDTO;
import com.todolist.api.dto.RegisterRequestDTO;
import com.todolist.api.dto.UserDTO;
import com.todolist.api.model.Role;
import com.todolist.api.model.User;
import com.todolist.api.repository.UserRepository;
import com.todolist.api.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;


    @Override
    public UserDTO register(RegisterRequestDTO registerRequest) {
        try {
            System.out.println("Starting register method with username: " + registerRequest.getUsername() + ", email: " + registerRequest.getEmail());
            
            // Check if username already exists
            System.out.println("Checking if username exists...");
            if (userRepository.existsByUsername(registerRequest.getUsername())) {
                System.out.println("Username already exists");
                throw new IllegalArgumentException("Username is already taken");
            }
            System.out.println("Username is available");

            // Check if email already exists
            System.out.println("Checking if email exists...");
            if (userRepository.existsByEmail(registerRequest.getEmail())) {
                System.out.println("Email already exists");
                throw new IllegalArgumentException("Email is already in use");
            }
            System.out.println("Email is available");

            // Create new user
            System.out.println("Creating new user...");
            User user = User.builder()
                    .username(registerRequest.getUsername())
                    .email(registerRequest.getEmail())
                    .password(passwordEncoder.encode(registerRequest.getPassword()))
                    .role(Role.USER)
                    .build();
            System.out.println("User created: " + user);

            System.out.println("Saving user to database...");
            userRepository.save(user);
            System.out.println("User saved successfully");

            // Convert to DTO and return
            System.out.println("Converting to DTO...");
            UserDTO userDTO = UserDTO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .build();
            System.out.println("DTO created: " + userDTO);
            return userDTO;
        } catch (Exception e) {
            System.err.println("Error in register method:");
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public JwtResponseDTO login(LoginRequestDTO loginRequest) {
        try {
            System.out.println("Starting login method with username: " + loginRequest.getUsername());
            
            // Authenticate user
            System.out.println("Authenticating user...");
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            System.out.println("Authentication successful: " + authentication);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("Generated authentication context");
            
            // Generate JWT token
            System.out.println("Generating JWT token...");
            String jwt = jwtUtils.generateJwtToken(authentication);
            System.out.println("JWT token generated: " + jwt);

            // Get username from authentication and find user in database
            String username = authentication.getName();
            System.out.println("Getting user from database with username: " + username);
            
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));
            System.out.println("User found: " + user);

            // Create and return JWT response
            System.out.println("Creating JWT response...");
            JwtResponseDTO response = JwtResponseDTO.builder()
                    .token(jwt)
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .build();
            System.out.println("JWT response created: " + response);
            
            return response;
        } catch (Exception e) {
            System.err.println("Error in login method:");
            e.printStackTrace();
            throw e;
        }
    }
}
