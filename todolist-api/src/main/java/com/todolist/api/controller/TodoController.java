package com.todolist.api.controller;

import com.todolist.api.dto.TodoDTO;
import com.todolist.api.model.Status;
import com.todolist.api.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @PostMapping
    public ResponseEntity<TodoDTO> createTodo(@RequestBody TodoDTO todoDTO) {
        TodoDTO createdTodo = todoService.createTodo(todoDTO);
        return new ResponseEntity<>(createdTodo, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoDTO> getTodoById(@PathVariable Long id) {
        TodoDTO todoDTO = todoService.getTodoById(id);
        return new ResponseEntity<>(todoDTO, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoDTO> updateTodo(@PathVariable Long id, @RequestBody TodoDTO todoDTO) {
        TodoDTO updatedTodo = todoService.updateTodo(id, todoDTO);
        return new ResponseEntity<>(updatedTodo, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping
    public ResponseEntity<Page<TodoDTO>> getAllTodos(Pageable pageable) {
        Page<TodoDTO> todos = todoService.getAllTodos(pageable);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }
    
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<TodoDTO>> getAllTodosForAdmin(Pageable pageable) {
        Page<TodoDTO> todos = todoService.getAllTodosForAdmin(pageable);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<TodoDTO>> getTodosByStatus(@PathVariable Status status, Pageable pageable) {
        Page<TodoDTO> todos = todoService.getTodosByStatus(status, pageable);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }

    @GetMapping("/due-before/{dateTime}")
    public ResponseEntity<Page<TodoDTO>> getTodosByDueDateBefore(
            @PathVariable LocalDateTime dateTime, Pageable pageable) {
        Page<TodoDTO> todos = todoService.getTodosByDueDateBefore(dateTime, pageable);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }

    @GetMapping("/due-after/{dateTime}")
    public ResponseEntity<Page<TodoDTO>> getTodosByDueDateAfter(
            @PathVariable LocalDateTime dateTime, Pageable pageable) {
        Page<TodoDTO> todos = todoService.getTodosByDueDateAfter(dateTime, pageable);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }

    @GetMapping("/due-between/{startDate}/{endDate}")
    public ResponseEntity<Page<TodoDTO>> getTodosByDueDateBetween(
            @PathVariable LocalDateTime startDate,
            @PathVariable LocalDateTime endDate,
            Pageable pageable) {
        Page<TodoDTO> todos = todoService.getTodosByDueDateBetween(startDate, endDate, pageable);
        return new ResponseEntity<>(todos, HttpStatus.OK);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TodoDTO> updateTodoStatus(
            @PathVariable Long id, @RequestBody Status status) {
        TodoDTO updatedTodo = todoService.updateTodoStatus(id, status);
        return new ResponseEntity<>(updatedTodo, HttpStatus.OK);
    }
}