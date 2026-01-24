package com.scrum.srumapp.taskhistory.infrastructure.mapper;

import com.scrum.srumapp.taskhistory.domain.model.TaskHistory;
import com.scrum.srumapp.taskhistory.infrastructure.entity.TaskHistoryEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TaskHistoryMapper {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "taskId", expression = "java(entity.getTask() != null ? entity.getTask().getId() : null)")
    @Mapping(target = "action", source = "action")
    @Mapping(target = "fieldName", source = "fieldName")
    @Mapping(target = "oldValue", source = "oldValue")
    @Mapping(target = "newValue", source = "newValue")
    @Mapping(target = "changedByUserId", expression = "java(entity.getChangedByUser() != null ? entity.getChangedByUser().getId() : null)")
    @Mapping(target = "changedAt", source = "changedAt")
    TaskHistory toDomain(TaskHistoryEntity entity);
    
    @Mapping(target = "id", source = "id")
    @Mapping(target = "task", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "changedByUser", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "action", source = "action")
    @Mapping(target = "fieldName", source = "fieldName")
    @Mapping(target = "oldValue", source = "oldValue")
    @Mapping(target = "newValue", source = "newValue")
    @Mapping(target = "changedAt", source = "changedAt")
    TaskHistoryEntity toEntity(TaskHistory domain);
}
