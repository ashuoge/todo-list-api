package com.todolist.api.service;

import com.todolist.api.dto.TodoDTO;
import com.todolist.api.mapper.TodoMapper;
import com.todolist.api.model.Action;
import com.todolist.api.model.Role;
import com.todolist.api.model.Status;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import com.todolist.api.repository.ActivityRepository;
import com.todolist.api.repository.TodoRepository;
import com.todolist.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    private final TodoMapper todoMapper;
    private final ActivityService activityService;
    private final ActivityRepository activityRepository;


    @Override
    public TodoDTO createTodo(TodoDTO todoDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Todo todo = todoMapper.todoDTOToTodo(todoDTO);
        todo.setUser(user);
        Todo savedTodo = todoRepository.save(todo);
        
        // Log activity
        activityService.logActivity(user, Action.CREATE, savedTodo);
        
        return todoMapper.todoToTodoDTO(savedTodo);
    }

    @Override
    public TodoDTO getTodoById(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // Check ownership or admin role
        if (!todo.getUser().equals(user) && !user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Access denied: You don't own this todo");
        }
        
        return todoMapper.todoToTodoDTO(todo);
    }

    @Override
    public TodoDTO updateTodo(Long id, TodoDTO todoDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // Check ownership or admin role
        if (!todo.getUser().equals(user) && !user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Access denied: You don't own this todo");
        }

        todoMapper.updateTodoFromDTO(todoDTO, todo);
        Todo updatedTodo = todoRepository.save(todo);
        
        // Log activity
        activityService.logActivity(user, Action.UPDATE, updatedTodo);
        
        return todoMapper.todoToTodoDTO(updatedTodo);
    }

    @Override
    @Transactional
    public void deleteTodo(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // Check ownership or admin role
        if (!todo.getUser().equals(user) && !user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Access denied: You don't own this todo");
        }
        
        // Log delete activity before deleting the todo (without setting todo reference to avoid foreign key constraint)
        activityService.logActivity(user, Action.DELETE, todo);
        
        // Delete related activities first to avoid foreign key constraint violation
        activityService.deleteActivitiesByTodoId(todo.getId());
        
        todoRepository.delete(todo);
    }

    @Override
    public Page<TodoDTO> getAllTodos(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return todoRepository.findByUser(user, pageable)
                .map(todoMapper::todoToTodoDTO);
    }

    @Override
    public Page<TodoDTO> getTodosByStatus(Status status, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return todoRepository.findByUserAndStatus(user, status, pageable)
                .map(todoMapper::todoToTodoDTO);
    }

    @Override
    public Page<TodoDTO> getTodosByDueDateBefore(LocalDateTime dueDate, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return todoRepository.findByUserAndDueDateBefore(user, dueDate, pageable)
                .map(todoMapper::todoToTodoDTO);
    }

    @Override
    public Page<TodoDTO> getTodosByDueDateAfter(LocalDateTime dueDate, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return todoRepository.findByUserAndDueDateAfter(user, dueDate, pageable)
                .map(todoMapper::todoToTodoDTO);
    }

    @Override
    public Page<TodoDTO> getTodosByDueDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return todoRepository.findByUserAndDueDateBetween(user, startDate, endDate, pageable)
                .map(todoMapper::todoToTodoDTO);
    }
    
    @Override
    public Page<TodoDTO> getAllTodosForAdmin(Pageable pageable) {
        return todoRepository.findAll(pageable)
                .map(todoMapper::todoToTodoDTO);
    }

    @Override
    public TodoDTO updateTodoStatus(Long id, Status status) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // Check ownership or admin role
        if (!todo.getUser().equals(user) && !user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Access denied: You don't own this todo");
        }
        
        boolean wasCompleted = todo.getStatus() == Status.COMPLETED;
        todo.setStatus(status);
        Todo updatedTodo = todoRepository.save(todo);
        
        // Log appropriate activity
        if (status == Status.COMPLETED && !wasCompleted) {
            activityService.logActivity(user, Action.COMPLETE, updatedTodo);
        } else {
            activityService.logActivity(user, Action.UPDATE, updatedTodo);
        }
        
        return todoMapper.todoToTodoDTO(updatedTodo);
    }
}
