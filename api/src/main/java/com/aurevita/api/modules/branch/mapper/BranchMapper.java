package com.aurevita.api.modules.branch.mapper;

import com.aurevita.api.modules.branch.dto.BranchRequest;
import com.aurevita.api.modules.branch.dto.BranchResponse;
import com.aurevita.api.modules.branch.entity.Branch;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BranchMapper {

    BranchResponse toResponse(Branch branch);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Branch toEntity(BranchRequest request);

    @BeanMapping(builder = @Builder(disableBuilder = true), nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntity(BranchRequest request, @MappingTarget Branch branch);
}
