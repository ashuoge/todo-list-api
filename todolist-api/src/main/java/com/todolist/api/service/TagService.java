package com.todolist.api.service;

import com.todolist.api.dto.TagDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TagService {
    TagDTO createTag(TagDTO tagDTO);
    TagDTO getTagById(Long id);
    Page<TagDTO> getAllTags(Pageable pageable);
    TagDTO updateTag(Long id, TagDTO tagDTO);
    void deleteTag(Long id);
    List<TagDTO> getTagsByNameIn(List<String> tagNames);
}