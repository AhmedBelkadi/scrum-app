package com.scrum.srumapp.userstoryhistory.infrastructure.mapper;

import com.scrum.srumapp.userstoryhistory.domain.model.UserStoryHistory;
import com.scrum.srumapp.userstoryhistory.infrastructure.entity.UserStoryHistoryEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserStoryHistoryMapper {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "userStoryId", expression = "java(entity.getUserStory() != null ? entity.getUserStory().getId() : null)")
    @Mapping(target = "action", source = "action")
    @Mapping(target = "fieldName", source = "fieldName")
    @Mapping(target = "oldValue", source = "oldValue")
    @Mapping(target = "newValue", source = "newValue")
    @Mapping(target = "changedByUserId", expression = "java(entity.getChangedByUser() != null ? entity.getChangedByUser().getId() : null)")
    @Mapping(target = "changedAt", source = "changedAt")
    UserStoryHistory toDomain(UserStoryHistoryEntity entity);
    
    @Mapping(target = "id", source = "id")
    @Mapping(target = "userStory", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "changedByUser", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "action", source = "action")
    @Mapping(target = "fieldName", source = "fieldName")
    @Mapping(target = "oldValue", source = "oldValue")
    @Mapping(target = "newValue", source = "newValue")
    @Mapping(target = "changedAt", source = "changedAt")
    UserStoryHistoryEntity toEntity(UserStoryHistory domain);
}
