package com.todolist.api.repository;

import com.todolist.api.model.Activity;
import com.todolist.api.model.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ActivityRepository {
    
    List<Activity> findByUserId(Long userId);
    List<Activity> findByTodoId(Long todoId);
    List<Activity> findAll();
    
    int insert(Activity activity);
    int deleteById(Long id);
    
    // 可以根据需要添加更多查询方法
    List<Activity> findByUserIdAndAction(@Param("userId") Long userId, @Param("action") String action);
    List<Activity> findByTodoIdOrderByTimestamp(Long todoId);
}