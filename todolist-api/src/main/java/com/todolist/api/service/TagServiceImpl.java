package com.todolist.api.service;

import com.todolist.api.dto.TagDTO;
import com.todolist.api.model.Tag;
import com.todolist.api.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    @Override
    public TagDTO createTag(TagDTO tagDTO) {
        // Check if tag with the same name already exists
        tagRepository.findByName(tagDTO.getName())
                .ifPresent(tag -> {
                    throw new RuntimeException("Tag already exists: " + tagDTO.getName());
                });

        Tag tag = mapToEntity(tagDTO);
        Tag savedTag = tagRepository.save(tag);
        return mapToDto(savedTag);
    }

    @Override
    public TagDTO getTagById(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + id));
        return mapToDto(tag);
    }

    @Override
    public Page<TagDTO> getAllTags(Pageable pageable) {
        return tagRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    @Override
    public TagDTO updateTag(Long id, TagDTO tagDTO) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + id));

        // Check if new name already exists
        tagRepository.findByName(tagDTO.getName())
                .ifPresent(existingTag -> {
                    if (!existingTag.getId().equals(id)) {
                        throw new RuntimeException("Tag already exists: " + tagDTO.getName());
                    }
                });

        tag.setName(tagDTO.getName());
        Tag updatedTag = tagRepository.save(tag);
        return mapToDto(updatedTag);
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found: " + id));
        
        // First delete all associations in the join table
        tagRepository.deleteTagAssociations(id);
        
        // Then delete the tag
        tagRepository.delete(tag);
    }

    @Override
    public List<TagDTO> getTagsByNameIn(List<String> tagNames) {
        List<Tag> tags = tagRepository.findByNameIn(tagNames);
        return tags.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private TagDTO mapToDto(Tag tag) {
        if (tag == null) {
            return null;
        }
        return TagDTO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .build();
    }

    private Tag mapToEntity(TagDTO dto) {
        if (dto == null) {
            return null;
        }
        return Tag.builder()
                .id(dto.getId())
                .name(dto.getName())
                .build();
    }
}