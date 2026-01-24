package com.scrum.srumapp.userstory.infrastructure.mapper;

import com.scrum.srumapp.userstory.domain.model.UserStory;
import com.scrum.srumapp.userstory.infrastructure.entity.UserStoryEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserStoryMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "epic", ignore = true) // Epic will be loaded separately if needed
    @Mapping(target = "productBacklog", ignore = true) // ProductBacklog will be loaded separately if needed
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(source = "storyPoints", target = "priority")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "acceptanceCriteria", source = "acceptanceCriteria")
    UserStory toDomain(UserStoryEntity entity);

    @Mapping(source = "priority", target = "storyPoints")
    @Mapping(target = "productBacklog", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "epic", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "sprintBacklog", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "acceptanceCriteria", source = "acceptanceCriteria")
    UserStoryEntity toEntity(UserStory domain);
}
