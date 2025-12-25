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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    private final TodoMapper todoMapper;
    private final ActivityService activityService;
    private final ActivityRepository activityRepository;

    @Override
    @Transactional
    public TodoDTO createTodo(TodoDTO todoDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Todo todo = todoMapper.todoDTOToTodo(todoDTO);
        todo.setUser(user);
        
        // 设置ID为null让MyBatis自动生成
        todoRepository.insert(todo);
        
        // 获取生成的ID的完整Todo
        Todo savedTodo = todoRepository.findByUser(user.getId()).stream()
                .filter(t -> t.getName().equals(todoDTO.getName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Failed to retrieve saved todo"));
        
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
        
        // 验证权限
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        return todoMapper.todoToTodoDTO(todo);
    }

    @Override
    @Transactional
    public TodoDTO updateTodo(Long id, TodoDTO todoDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Todo existingTodo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // 验证权限
        if (!existingTodo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        Todo updatedTodo = todoMapper.todoDTOToTodo(todoDTO);
        updatedTodo.setId(id);
        updatedTodo.setUser(user);
        
        todoRepository.update(updatedTodo);
        
        // Log activity
        activityService.logActivity(user, Action.UPDATE, updatedTodo);
        
        Todo resultTodo = todoRepository.findByUser(user.getId()).stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(existingTodo);
        
        return todoMapper.todoToTodoDTO(resultTodo);
    }

    @Override
    @Transactional
    public void deleteTodo(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // 验证权限
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        todoRepository.deleteById(id);
        
        // Log activity
        activityService.logActivity(user, Action.DELETE, todo);
    }

    @Override
    public Page<TodoDTO> getAllTodos(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<Todo> todos = todoRepository.findByUserId(user.getId());
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = start + pageable.getPageSize();
        List<Todo> pageTodos = todos.subList(start, Math.min(end, todos.size()));
        
        List<TodoDTO> todoDTOs = pageTodos.stream()
                .map(todoMapper::todoToTodoDTO)
                .collect(java.util.stream.Collectors.toList());
        
        return new PageImpl<>(todoDTOs, pageable, todos.size());
    }

    @Override
    public Page<TodoDTO> getAllTodosForAdmin(Pageable pageable) {
        List<Todo> allTodos = todoRepository.findAllForAdmin();
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = start + pageable.getPageSize();
        List<Todo> pageTodos = allTodos.subList(start, Math.min(end, allTodos.size()));
        
        List<TodoDTO> todoDTOs = pageTodos.stream()
                .map(todoMapper::todoToTodoDTO)
                .collect(java.util.stream.Collectors.toList());
        
        return new PageImpl<>(todoDTOs, pageable, allTodos.size());
    }

    @Override
    public Page<TodoDTO> getTodosByStatus(Status status, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<Todo> todos = todoRepository.findByUserIdAndStatus(user.getId(), status);
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = start + pageable.getPageSize();
        List<Todo> pageTodos = todos.subList(start, Math.min(end, todos.size()));
        
        List<TodoDTO> todoDTOs = pageTodos.stream()
                .map(todoMapper::todoToTodoDTO)
                .collect(java.util.stream.Collectors.toList());
        
        return new PageImpl<>(todoDTOs, pageable, todos.size());
    }

    @Override
    public Page<TodoDTO> getTodosByDueDateBefore(LocalDateTime dueDate, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<Todo> todos = todoRepository.findByUserIdAndDueDateBefore(user.getId(), dueDate);
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = start + pageable.getPageSize();
        List<Todo> pageTodos = todos.subList(start, Math.min(end, todos.size()));
        
        List<TodoDTO> todoDTOs = pageTodos.stream()
                .map(todoMapper::todoToTodoDTO)
                .collect(java.util.stream.Collectors.toList());
        
        return new PageImpl<>(todoDTOs, pageable, todos.size());
    }

    @Override
    public Page<TodoDTO> getTodosByDueDateAfter(LocalDateTime dueDate, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<Todo> todos = todoRepository.findByUserIdAndDueDateAfter(user.getId(), dueDate);
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = start + pageable.getPageSize();
        List<Todo> pageTodos = todos.subList(start, Math.min(end, todos.size()));
        
        List<TodoDTO> todoDTOs = pageTodos.stream()
                .map(todoMapper::todoToTodoDTO)
                .collect(java.util.stream.Collectors.toList());
        
        return new PageImpl<>(todoDTOs, pageable, todos.size());
    }

    @Override
    public Page<TodoDTO> getTodosByDueDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<Todo> todos = todoRepository.findByUserIdAndDueDateBetween(user.getId(), startDate, endDate);
        
        // 手动分页
        int start = (int) pageable.getOffset();
        int end = start + pageable.getPageSize();
        List<Todo> pageTodos = todos.subList(start, Math.min(end, todos.size()));
        
        List<TodoDTO> todoDTOs = pageTodos.stream()
                .map(todoMapper::todoToTodoDTO)
                .collect(java.util.stream.Collectors.toList());
        
        return new PageImpl<>(todoDTOs, pageable, todos.size());
    }

    @Override
    @Transactional
    public TodoDTO updateTodoStatus(Long id, Status status) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found: " + id));
        
        // 验证权限
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        todo.setStatus(status);
        todoRepository.update(todo);
        
        // Log activity
        activityService.logActivity(user, Action.UPDATE, todo);
        
        Todo resultTodo = todoRepository.findByUser(user.getId()).stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(todo);
        
        return todoMapper.todoToTodoDTO(resultTodo);
    }
}