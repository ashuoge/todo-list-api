package com.todolist.api.repository;

import com.todolist.api.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface UserRepository {
    
    User findByUsername(@Param("username") String username);
    User findById(Long id);
    int insert(User user);
    int update(User user);
    int deleteById(Long id);
    boolean existsByUsername(@Param("username") String username);
}