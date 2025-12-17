package com.todolist.api.service;

import com.todolist.api.model.Action;
import com.todolist.api.model.Activity;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;

import java.util.List;

public interface ActivityService {
    void logActivity(User user, Action action, Todo todo);
    List<Activity> getUserActivities(User user);
    List<Activity> getTodoActivities(Long todoId);
    void deleteActivitiesByTodoId(Long todoId);
}