package com.todolist.api.mapper;

import com.todolist.api.dto.TodoDTO;
import com.todolist.api.model.Tag;
import com.todolist.api.model.Todo;
import com.todolist.api.repository.TagRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public abstract class TodoMapper {

    @Autowired
    protected TagRepository tagRepository;

    @Mapping(target = "tags", expression = "java(mapTagsToStrings(todo.getTags()))")
    @Mapping(target = "userId", source = "user.id")
    public abstract TodoDTO todoToTodoDTO(Todo todo);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "tags", expression = "java(mapStringsToTags(todoDTO.getTags()))")
    public abstract Todo todoDTOToTodo(TodoDTO todoDTO);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "tags", expression = "java(mapStringsToTags(todoDTO.getTags()))")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    public abstract void updateTodoFromDTO(TodoDTO todoDTO, @MappingTarget Todo todo);

    protected List<String> mapTagsToStrings(List<Tag> tags) {
        if (tags == null) {
            return new ArrayList<>();
        }
        return tags.stream()
                .map(Tag::getName)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    protected List<Tag> mapStringsToTags(List<String> tagNames) {
        if (tagNames == null) {
            return new ArrayList<>();
        }
        return tagNames.stream()
                .map(this::getOrCreateTag)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private Tag getOrCreateTag(String tagName) {
        Optional<Tag> existingTag = tagRepository.findByName(tagName);
        if (existingTag.isPresent()) {
            return existingTag.get();
        }
        Tag newTag = Tag.builder().name(tagName).build();
        return tagRepository.save(newTag);
    }
}
