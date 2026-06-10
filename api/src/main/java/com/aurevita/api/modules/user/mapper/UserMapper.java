package com.aurevita.api.modules.user.mapper;

import com.aurevita.api.modules.user.dto.UserRequest;
import com.aurevita.api.modules.user.dto.UserResponse;
import com.aurevita.api.modules.user.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    User toEntity(UserRequest request);

    @BeanMapping(builder = @Builder(disableBuilder = true), nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntity(UserRequest request, @MappingTarget User user);
}
