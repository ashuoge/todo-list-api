package com.todolist.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todolist.api.model.Role;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import com.todolist.api.repository.ActivityRepository;
import com.todolist.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private ActivityRepository activityRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final User mockUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .password("password")
            .role(Role.USER)
            .build();

    private final User mockAdminUser = User.builder()
            .id(2L)
            .username("admin")
            .email("admin@example.com")
            .password("password")
            .role(Role.ADMIN)
            .build();

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetAllUsers_AsAdmin() throws Exception {
        // Arrange
        List<User> users = List.of(mockUser, mockAdminUser);
        Page<User> userPage = new PageImpl<>(users);

        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);

        // Act & Assert
        mockMvc.perform(get("/api/users/admin/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].username").value("testuser"))
                .andExpect(jsonPath("$.content[1].username").value("admin"));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testGetAllUsers_AsUser_Forbidden() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/users/admin/all"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetUserById_AsAdmin() throws Exception {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(mockUser));

        // Act & Assert
        mockMvc.perform(get("/api/users/admin/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetUserById_NotFound() throws Exception {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/users/admin/999"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testUpdateUserRole() throws Exception {
        // Arrange
        User updatedUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(mockUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        // Act & Assert
        mockMvc.perform(patch("/api/users/admin/1/role")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Role.ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteUser() throws Exception {
        // Arrange
        Todo mockTodo = Todo.builder()
                .id(1L)
                .name("Test Todo")
                .user(mockUser)
                .build();

        mockUser.setTodos(List.of(mockTodo));

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(mockUser));
        doNothing().when(activityRepository).deleteByTodoId(anyLong());
        doNothing().when(userRepository).delete(any(User.class));

        // Act & Assert
        mockMvc.perform(delete("/api/users/admin/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        // Verify the deletion process
        verify(userRepository, times(1)).findById(1L);
        verify(activityRepository, times(1)).deleteByTodoId(1L);
        verify(userRepository, times(1)).delete(mockUser);
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void testDeleteUser_AsUser_Forbidden() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/users/admin/1")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteUser_NotFound() throws Exception {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(delete("/api/users/admin/999")
                        .with(csrf()))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void testMakeUserAdmin() throws Exception {
        // Arrange
        User updatedUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(mockUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        // Act & Assert
        mockMvc.perform(post("/api/users/make-admin/testuser")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("User testuser is now admin"));
    }
}