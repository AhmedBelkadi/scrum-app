package com.scrum.srumapp.productbacklog.infrastructure.mapper;

import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.productbacklog.infrastructure.entity.ProductBacklogEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductBacklogMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "epics", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductBacklog toDomain(ProductBacklogEntity entity);

    @Mapping(target = "project", ignore = true) // Handled manually in repository adapter
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductBacklogEntity toEntity(ProductBacklog domain);
}
