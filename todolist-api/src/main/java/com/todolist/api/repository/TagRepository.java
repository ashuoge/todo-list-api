package com.todolist.api.repository;

import com.todolist.api.model.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface TagRepository {
    
    List<Tag> findAll();
    Tag findById(Long id);
    int insert(Tag tag);
    int update(Tag tag);
    int deleteById(Long id);
    boolean existsByName(@Param("name") String name);
    List<Tag> findByNameIn(@Param("names") List<String> names);
}