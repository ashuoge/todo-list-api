package com.todolist.api.repository;

import com.todolist.api.model.Activity;
import com.todolist.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByUserOrderByTimestampDesc(User user);
    List<Activity> findByTodoIdOrderByTimestampDesc(Long todoId);
    void deleteByTodoId(Long todoId);
}
