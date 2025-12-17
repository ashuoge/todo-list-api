package com.todolist.api.repository;

import com.todolist.api.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByName(String name);
    Boolean existsByName(String name);
    List<Tag> findByNameIn(List<String> names);
    
    @Modifying
    @Query(value = "DELETE FROM todo_tags WHERE tag_id = :tagId", nativeQuery = true)
    void deleteTagAssociations(Long tagId);
}
