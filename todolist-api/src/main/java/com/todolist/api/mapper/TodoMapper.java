package com.todolist.api.mapper;

import com.todolist.api.dto.TodoDTO;
import com.todolist.api.model.Priority;
import com.todolist.api.model.Status;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TodoMapper {

    public Todo todoDTOToTodo(TodoDTO dto) {
        if (dto == null) return null;
        
        return Todo.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .dueDate(dto.getDueDate())
                .priority(dto.getPriority())
                .status(dto.getStatus())
                .tags(dto.getTags() != null ? dto.getTags() : new ArrayList<>())
                .build();
    }

    public TodoDTO todoToTodoDTO(Todo todo) {
        if (todo == null) return null;
        
        return TodoDTO.builder()
                .id(todo.getId())
                .name(todo.getName())
                .description(todo.getDescription())
                .dueDate(todo.getDueDate())
                .priority(todo.getPriority())
                .status(todo.getStatus())
                .tags(todo.getTags() != null ? todo.getTags() : new ArrayList<>())
                .userId(todo.getUser() != null ? todo.getUser().getId() : null)
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }
}