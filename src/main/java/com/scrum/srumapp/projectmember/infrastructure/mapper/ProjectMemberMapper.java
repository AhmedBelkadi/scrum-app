package com.scrum.srumapp.projectmember.infrastructure.mapper;

import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.projectmember.infrastructure.entity.ProjectMemberEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "id", source = "id")
    ProjectMember toDomain(ProjectMemberEntity entity);
    
    @Mapping(target = "user", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "project", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "role", source = "role")
    @Mapping(target = "joinedAt", source = "joinedAt")
    @Mapping(target = "id", source = "id")
    ProjectMemberEntity toEntity(ProjectMember domain);
}
