package com.todolist.api.service;

import com.todolist.api.dto.TagDTO;
import com.todolist.api.model.Tag;
import com.todolist.api.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    @Override
    @Transactional
    public TagDTO createTag(TagDTO tagDTO) {
        Tag tag = Tag.builder()
                .name(tagDTO.getName())
                .build();
        
        tagRepository.insert(tag);
        
        // 获取生成的ID的完整Tag
        Tag savedTag = tagRepository.findAll().stream()
                .filter(t -> t.getName().equals(tagDTO.getName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Failed to retrieve saved tag"));
        
        return TagDTO.builder()
                .id(savedTag.getId())
                .name(savedTag.getName())
                .build();
    }

    @Override
    public TagDTO getTagById(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + id));
        
        return TagDTO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .build();
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        // 检查标签是否存在
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + id));
        
        tagRepository.deleteById(id);
    }

    @Override
    @Transactional
    public TagDTO updateTag(Long id, TagDTO tagDTO) {
        Tag existingTag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + id));

        Tag updatedTag = Tag.builder()
                .id(id)
                .name(tagDTO.getName())
                .build();
        
        tagRepository.update(updatedTag);
        
        return TagDTO.builder()
                .id(updatedTag.getId())
                .name(updatedTag.getName())
                .build();
    }

    @Override
    public List<TagDTO> getAllTags() {
        List<Tag> tags = tagRepository.findAll();
        return tags.stream()
                .map(tag -> TagDTO.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .build())
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<TagDTO> getTagsByNameIn(List<String> names) {
        List<Tag> tags = tagRepository.findByNameIn(names);
        return tags.stream()
                .map(tag -> TagDTO.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .build())
                .collect(java.util.stream.Collectors.toList());
    }
}