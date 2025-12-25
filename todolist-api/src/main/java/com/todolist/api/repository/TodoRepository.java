package com.todolist.api.repository;

import com.todolist.api.model.Status;
import com.todolist.api.model.Todo;
import com.todolist.api.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
@Repository
public interface TodoRepository {
    
    // 基础CRUD操作
    List<Todo> findAll();
    Todo findById(Long id);
    int insert(Todo todo);
    int update(Todo todo);
    int deleteById(Long id);
    
    // 用户相关查询
    List<Todo> findByUserId(Long userId);
    List<Todo> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Status status);
    List<Todo> findByUserIdAndDueDateBefore(@Param("userId") Long userId, @Param("dueDate") LocalDateTime dueDate);
    List<Todo> findByUserIdAndDueDateAfter(@Param("userId") Long userId, @Param("dueDate") LocalDateTime dueDate);
    List<Todo> findByUserIdAndDueDateBetween(@Param("userId") Long userId, 
                                         @Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    // 管理员查询
    List<Todo> findAllForAdmin();
    
    // 分页查询支持
    default Page<Todo> findByUser(User user, Pageable pageable) {
        // 转换Pageable到MyBatis分页参数
        int offset = (int) pageable.getOffset();
        int limit = pageable.getPageSize();
        List<Todo> todos = findByUserIdWithPagination(user.getId(), offset, limit);
        return new org.springframework.data.domain.PageImpl<>(todos, pageable, countByUserId(user.getId()));
    }
    
    default List<Todo> findByUserIdWithPagination(Long userId, int offset, int limit) {
        // 可以在XML中实现复杂分页逻辑
        return findByUserId(userId); // 简化版本，实际需要根据需求调整
    }
    
    default int countByUserId(Long userId) {
        List<Todo> todos = findByUserId(userId);
        return todos != null ? todos.size() : 0;
    }
}