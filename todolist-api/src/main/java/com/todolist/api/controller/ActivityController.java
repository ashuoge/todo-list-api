package com.todolist.api.controller;

import com.todolist.api.model.Activity;
import com.todolist.api.model.User;
import com.todolist.api.repository.UserRepository;
import com.todolist.api.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Activity>> getUserActivities() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        List<Activity> activities = activityService.getUserActivities(user);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/todo/{todoId}")
    public ResponseEntity<List<Activity>> getTodoActivities(@PathVariable Long todoId) {
        List<Activity> activities = activityService.getTodoActivities(todoId);
        return ResponseEntity.ok(activities);
    }
}