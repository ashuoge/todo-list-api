package com.todolist.api.service;

import com.todolist.api.dto.TodoDTO;
import com.todolist.api.mapper.TodoMapper;
import com.todolist.api.model.Status;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import com.todolist.api.repository.ActivityRepository;
import com.todolist.api.repository.TodoRepository;
import com.todolist.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.mockito.Mockito.mock;
import java.util.ArrayList;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ActivityService activityService;

    // Real test implementation of TodoMapper
    private final TodoMapper todoMapper = new TodoMapper() {
        @Override
        public TodoDTO todoToTodoDTO(Todo todo) {
            if (todo == null) return null;
            return TodoDTO.builder()
                    .id(todo.getId())
                    .name(todo.getName())
                    .description(todo.getDescription())
                    .dueDate(todo.getDueDate())
                    .status(todo.getStatus())
                    .priority(todo.getPriority())
                    .userId(todo.getUser() != null ? todo.getUser().getId() : null)
                    .build();
        }

        @Override
        public Todo todoDTOToTodo(TodoDTO todoDTO) {
            if (todoDTO == null) return null;
            Todo todo = new Todo();
            todo.setId(todoDTO.getId());
            todo.setName(todoDTO.getName());
            todo.setDescription(todoDTO.getDescription());
            todo.setDueDate(todoDTO.getDueDate());
            todo.setStatus(todoDTO.getStatus());
            todo.setPriority(todoDTO.getPriority());
            return todo;
        }

        @Override
        public void updateTodoFromDTO(TodoDTO todoDTO, Todo todo) {
            if (todoDTO == null || todo == null) return;
            if (todoDTO.getName() != null) {
                todo.setName(todoDTO.getName());
            }
            if (todoDTO.getDescription() != null) {
                todo.setDescription(todoDTO.getDescription());
            }
            if (todoDTO.getDueDate() != null) {
                todo.setDueDate(todoDTO.getDueDate());
            }
            if (todoDTO.getStatus() != null) {
                todo.setStatus(todoDTO.getStatus());
            }
            if (todoDTO.getPriority() != null) {
                todo.setPriority(todoDTO.getPriority());
            }
        }
    };

    @Mock
    private ActivityRepository activityRepository;

    private TodoServiceImpl todoService;

    

    @BeforeEach
    void setUp() {
        // Set up a real SecurityContext with a real Authentication object
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                "testuser",
                "password",
                new ArrayList<>()
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Create TodoServiceImpl manually with all dependencies
        todoService = new TodoServiceImpl(
                todoRepository,
                userRepository,
                todoMapper,
                activityService,
                activityRepository
        );

        // Mock user repository to return the mock user for all tests
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(mockUser));
    }

    private final User mockUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .password("password")
            .build();

    private final Todo mockTodo = Todo.builder()
            .id(1L)
            .name("Test Todo")
            .description("Test Description")
            .dueDate(LocalDateTime.now().plusDays(1))
            .status(Status.NOT_STARTED)
            .user(mockUser)
            .build();

    private final TodoDTO mockTodoDTO = TodoDTO.builder()
            .id(1L)
            .name("Test Todo")
            .description("Test Description")
            .dueDate(LocalDateTime.now().plusDays(1))
            .status(Status.NOT_STARTED)
            .build();

    @Test
    void testCreateTodo() {
        // Arrange
        when(todoRepository.save(any(Todo.class))).thenReturn(mockTodo);

        // Act
        TodoDTO createdTodo = todoService.createTodo(mockTodoDTO);

        // Assert
        assertNotNull(createdTodo);
        assertEquals(mockTodoDTO.getName(), createdTodo.getName());
        assertEquals(mockTodoDTO.getDescription(), createdTodo.getDescription());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void testGetTodoById() {
        // Arrange
        when(todoRepository.findById(anyLong())).thenReturn(Optional.of(mockTodo));

        // Act
        TodoDTO todo = todoService.getTodoById(1L);

        // Assert
        assertNotNull(todo);
        assertEquals(mockTodo.getName(), todo.getName());
        verify(todoRepository, times(1)).findById(anyLong());
    }

    @Test
    void testUpdateTodo() {
        // Arrange
        Todo updatedTodo = Todo.builder()
                .id(1L)
                .name("Updated Todo")
                .description("Updated Description")
                .dueDate(LocalDateTime.now().plusDays(2))
                .status(Status.IN_PROGRESS)
                .user(mockUser)
                .build();

        when(todoRepository.findById(anyLong())).thenReturn(Optional.of(mockTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(updatedTodo);

        TodoDTO updatedTodoDTO = mockTodoDTO;
        updatedTodoDTO.setName("Updated Todo");
        updatedTodoDTO.setDescription("Updated Description");

        // Act
        TodoDTO result = todoService.updateTodo(1L, updatedTodoDTO);

        // Assert
        assertNotNull(result);
        assertEquals(updatedTodoDTO.getName(), result.getName());
        assertEquals(updatedTodoDTO.getDescription(), result.getDescription());
        verify(todoRepository, times(1)).findById(anyLong());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    @Test
    void testDeleteTodo() {
        // Arrange
        when(todoRepository.findById(anyLong())).thenReturn(Optional.of(mockTodo));
        doNothing().when(todoRepository).delete(any(Todo.class));
        doNothing().when(activityService).deleteActivitiesByTodoId(anyLong());
        doNothing().when(activityService).logActivity(any(User.class), any(com.todolist.api.model.Action.class), any(Todo.class));

        // Act
        todoService.deleteTodo(1L);

        // Assert - Verify all steps in the delete process
        verify(todoRepository, times(1)).findById(anyLong());
        verify(activityService, times(1)).logActivity(any(User.class), eq(com.todolist.api.model.Action.DELETE), any(Todo.class));
        verify(activityService, times(1)).deleteActivitiesByTodoId(eq(1L));
        verify(todoRepository, times(1)).delete(any(Todo.class));
    }

    @Test
    void testGetAllTodos() {
        // Arrange
        List<Todo> todos = List.of(mockTodo);
        Page<Todo> todoPage = new PageImpl<>(todos);
        Pageable pageable = PageRequest.of(0, 10);

        when(todoRepository.findByUser(any(User.class), any(Pageable.class))).thenReturn(todoPage);

        // Act
        Page<TodoDTO> result = todoService.getAllTodos(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(todoRepository, times(1)).findByUser(any(User.class), any(Pageable.class));
    }

    @Test
    void testGetTodosByStatus() {
        // Arrange
        List<Todo> todos = List.of(mockTodo);
        Page<Todo> todoPage = new PageImpl<>(todos);
        Pageable pageable = PageRequest.of(0, 10);

        when(todoRepository.findByUserAndStatus(any(User.class), any(Status.class), any(Pageable.class))).thenReturn(todoPage);

        // Act
        Page<TodoDTO> result = todoService.getTodosByStatus(Status.NOT_STARTED, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(todoRepository, times(1)).findByUserAndStatus(any(User.class), any(Status.class), any(Pageable.class));
    }

    @Test
    void testUpdateTodoStatus() {
        // Arrange
        Todo updatedTodo = Todo.builder()
                .id(1L)
                .name("Test Todo")
                .description("Test Description")
                .dueDate(LocalDateTime.now().plusDays(1))
                .status(Status.COMPLETED)
                .user(mockUser)
                .build();

        when(todoRepository.findById(anyLong())).thenReturn(Optional.of(mockTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(updatedTodo);

        // Act
        TodoDTO result = todoService.updateTodoStatus(1L, Status.COMPLETED);

        // Assert
        assertNotNull(result);
        assertEquals(Status.COMPLETED, result.getStatus());
        verify(todoRepository, times(1)).findById(anyLong());
        verify(todoRepository, times(1)).save(any(Todo.class));
    }
}
