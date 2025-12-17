package com.todolist.api.controller;

import com.todolist.api.dto.UserDTO;
import com.todolist.api.model.Role;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import com.todolist.api.repository.ActivityRepository;
import com.todolist.api.repository.UserRepository;
import com.todolist.api.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<User>> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/admin/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUserRole(@PathVariable Long id, @RequestBody Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        
        user.setRole(role);
        User updatedUser = userRepository.save(user);
        
        return ResponseEntity.ok(updatedUser);
    }

    // Temporary method to make first user admin (remove in production)
    @PostMapping("/make-admin/{username}")
    @Transactional
    public ResponseEntity<String> makeUserAdmin(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        
        return ResponseEntity.ok("User " + username + " is now admin");
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        
        // Get all todos for this user
        List<Todo> todos = user.getTodos();
        
        // For each todo, delete associated activities first
        for (Todo todo : todos) {
            // Delete activities associated with this todo
            activityRepository.deleteByTodoId(todo.getId());
        }
        
        // Now delete the user (cascade will delete todos)
        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }
}
