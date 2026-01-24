package com.scrum.srumapp.sprintbacklog.infrastructure.mapper;

import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.sprintbacklog.infrastructure.entity.SprintBacklogEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface SprintBacklogMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "userStories", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "endDate", source = "endDate")
    @Mapping(target = "status", source = "status")
    SprintBacklog toDomain(SprintBacklogEntity entity);

    @Mapping(target = "project", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "endDate", source = "endDate")
    @Mapping(target = "status", source = "status")
    SprintBacklogEntity toEntity(SprintBacklog domain);
}
