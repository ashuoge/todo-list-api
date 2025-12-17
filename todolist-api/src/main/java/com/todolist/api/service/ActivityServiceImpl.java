package com.todolist.api.service;

import com.todolist.api.model.Action;
import com.todolist.api.model.Activity;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import com.todolist.api.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository activityRepository;

    @Override
    @Transactional
    public void logActivity(User user, Action action, Todo todo) {
        Activity activity = Activity.builder()
                .user(user)
                .action(action)
                .build();
        // Only set todo if it's not a delete action to avoid foreign key constraint
        if (action != Action.DELETE && todo != null) {
            activity.setTodo(todo);
        }
        activityRepository.save(activity);
    }

    @Override
    public List<Activity> getUserActivities(User user) {
        return activityRepository.findByUserOrderByTimestampDesc(user);
    }

    @Override
    public List<Activity> getTodoActivities(Long todoId) {
        return activityRepository.findByTodoIdOrderByTimestampDesc(todoId);
    }

    @Override
    @Transactional
    public void deleteActivitiesByTodoId(Long todoId) {
        activityRepository.deleteByTodoId(todoId);
    }
}