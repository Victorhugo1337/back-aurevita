package com.aurevita.api.modules.movement.mapper;

import com.aurevita.api.modules.movement.dto.MovementRequest;
import com.aurevita.api.modules.movement.dto.MovementResponse;
import com.aurevita.api.modules.movement.entity.Movement;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MovementMapper {

    MovementResponse toResponse(Movement movement);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "manual", constant = "true")
    Movement toEntity(MovementRequest request);
}
