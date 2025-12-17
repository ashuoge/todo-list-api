package com.todolist.api.mapper;

import com.todolist.api.dto.TagDTO;
import com.todolist.api.model.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TagMapper {
    Tag tagDTOToTag(TagDTO tagDTO);
    TagDTO tagToTagDTO(Tag tag);
    void updateTagFromDTO(TagDTO tagDTO, @MappingTarget Tag tag);
}