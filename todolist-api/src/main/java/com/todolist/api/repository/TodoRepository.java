package com.todolist.api.repository;

import com.todolist.api.model.Status;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    Page<Todo> findByUser(User user, Pageable pageable);
    Page<Todo> findByUserAndStatus(User user, Status status, Pageable pageable);
    Page<Todo> findByUserAndDueDateBefore(User user, LocalDateTime dueDate, Pageable pageable);
    Page<Todo> findByUserAndDueDateAfter(User user, LocalDateTime dueDate, Pageable pageable);
    Page<Todo> findByUserAndDueDateBetween(User user, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}
