package com.todolist.api.service;

import com.todolist.api.dto.JwtResponseDTO;
import com.todolist.api.dto.LoginRequestDTO;
import com.todolist.api.dto.RegisterRequestDTO;
import com.todolist.api.dto.UserDTO;

public interface AuthenticationService {
    UserDTO register(RegisterRequestDTO registerRequest);
    JwtResponseDTO login(LoginRequestDTO loginRequest);
}
