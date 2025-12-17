package com.todolist.api.service;

import com.todolist.api.dto.TodoDTO;
import com.todolist.api.model.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface TodoService {
    TodoDTO createTodo(TodoDTO todoDTO);
    TodoDTO getTodoById(Long id);
    TodoDTO updateTodo(Long id, TodoDTO todoDTO);
    void deleteTodo(Long id);
    Page<TodoDTO> getAllTodos(Pageable pageable);
    Page<TodoDTO> getAllTodosForAdmin(Pageable pageable);
    Page<TodoDTO> getTodosByStatus(Status status, Pageable pageable);
    Page<TodoDTO> getTodosByDueDateBefore(LocalDateTime dueDate, Pageable pageable);
    Page<TodoDTO> getTodosByDueDateAfter(LocalDateTime dueDate, Pageable pageable);
    Page<TodoDTO> getTodosByDueDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    TodoDTO updateTodoStatus(Long id, Status status);
}
