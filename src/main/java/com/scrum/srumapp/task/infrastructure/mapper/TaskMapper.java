package com.scrum.srumapp.task.infrastructure.mapper;

import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.task.infrastructure.entity.TaskEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "assignedTo", ignore = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    Task toDomain(TaskEntity entity);

    @Mapping(target = "userStory", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "assignedTo", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    TaskEntity toEntity(Task domain);
}
