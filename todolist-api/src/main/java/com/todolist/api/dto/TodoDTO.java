package com.todolist.api.dto;

import com.todolist.api.model.Priority;
import com.todolist.api.model.Status;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TodoDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime dueDate;
    private Status status;
    private Priority priority;
    private List<String> tags;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
