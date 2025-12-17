package com.todolist.api.service;

import com.todolist.api.dto.TagDTO;
import com.todolist.api.model.Tag;
import com.todolist.api.repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TagServiceTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagServiceImpl tagService;

    private final Tag mockTag = Tag.builder()
            .id(1L)
            .name("Test Tag")
            .build();

    private final TagDTO mockTagDTO = TagDTO.builder()
            .id(1L)
            .name("Test Tag")
            .build();

    @Test
    void testCreateTag_Success() {
        // Arrange
        when(tagRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenReturn(mockTag);

        // Act
        TagDTO result = tagService.createTag(mockTagDTO);

        // Assert
        assertNotNull(result);
        assertEquals(mockTagDTO.getName(), result.getName());
        verify(tagRepository, times(1)).save(any(Tag.class));
    }

    @Test
    void testCreateTag_TagAlreadyExists() {
        // Arrange
        when(tagRepository.findByName(anyString())).thenReturn(Optional.of(mockTag));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tagService.createTag(mockTagDTO);
        });

        assertEquals("Tag already exists: " + mockTagDTO.getName(), exception.getMessage());
        verify(tagRepository, never()).save(any(Tag.class));
    }

    @Test
    void testGetTagById_Success() {
        // Arrange
        when(tagRepository.findById(anyLong())).thenReturn(Optional.of(mockTag));

        // Act
        TagDTO result = tagService.getTagById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(mockTag.getName(), result.getName());
        verify(tagRepository, times(1)).findById(anyLong());
    }

    @Test
    void testGetTagById_NotFound() {
        // Arrange
        when(tagRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tagService.getTagById(1L);
        });

        assertEquals("Tag not found: 1", exception.getMessage());
    }

    @Test
    void testGetAllTags() {
        // Arrange
        List<Tag> tags = List.of(mockTag);
        Page<Tag> tagPage = new PageImpl<>(tags);
        Pageable pageable = PageRequest.of(0, 10);

        when(tagRepository.findAll(any(Pageable.class))).thenReturn(tagPage);

        // Act
        Page<TagDTO> result = tagService.getAllTags(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(tagRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testUpdateTag_Success() {
        // Arrange
        Tag updatedTag = Tag.builder()
                .id(1L)
                .name("Updated Tag")
                .build();

        when(tagRepository.findById(anyLong())).thenReturn(Optional.of(mockTag));
        when(tagRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenReturn(updatedTag);

        TagDTO updateDTO = TagDTO.builder()
                .name("Updated Tag")
                .build();

        // Act
        TagDTO result = tagService.updateTag(1L, updateDTO);

        // Assert
        assertNotNull(result);
        assertEquals(updateDTO.getName(), result.getName());
        verify(tagRepository, times(1)).findById(anyLong());
        verify(tagRepository, times(1)).save(any(Tag.class));
    }

    @Test
    void testUpdateTag_NameAlreadyExists() {
        // Arrange
        Tag existingTag = Tag.builder()
                .id(2L)
                .name("Existing Tag")
                .build();

        when(tagRepository.findById(anyLong())).thenReturn(Optional.of(mockTag));
        when(tagRepository.findByName(anyString())).thenReturn(Optional.of(existingTag));

        TagDTO updateDTO = TagDTO.builder()
                .name("Existing Tag")
                .build();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tagService.updateTag(1L, updateDTO);
        });

        assertEquals("Tag already exists: " + updateDTO.getName(), exception.getMessage());
        verify(tagRepository, never()).save(any(Tag.class));
    }

    @Test
    void testDeleteTag_Success() {
        // Arrange
        when(tagRepository.findById(anyLong())).thenReturn(Optional.of(mockTag));
        doNothing().when(tagRepository).deleteTagAssociations(anyLong());
        doNothing().when(tagRepository).delete(any(Tag.class));

        // Act
        tagService.deleteTag(1L);

        // Assert
        verify(tagRepository, times(1)).findById(anyLong());
        verify(tagRepository, times(1)).deleteTagAssociations(eq(1L));
        verify(tagRepository, times(1)).delete(any(Tag.class));
    }

    @Test
    void testDeleteTag_NotFound() {
        // Arrange
        when(tagRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tagService.deleteTag(1L);
        });

        assertEquals("Tag not found: 1", exception.getMessage());
        verify(tagRepository, never()).delete(any(Tag.class));
    }

    @Test
    void testGetTagsByNameIn() {
        // Arrange
        List<String> tagNames = List.of("Tag1", "Tag2");
        List<Tag> tags = List.of(mockTag);

        when(tagRepository.findByNameIn(any(List.class))).thenReturn(tags);

        // Act
        List<TagDTO> result = tagService.getTagsByNameIn(tagNames);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tagRepository, times(1)).findByNameIn(any(List.class));
    }
}