package com.aurevita.api.modules.invoiceconfig.mapper;

import com.aurevita.api.modules.invoiceconfig.dto.InvoiceConfigRequest;
import com.aurevita.api.modules.invoiceconfig.dto.InvoiceConfigResponse;
import com.aurevita.api.modules.invoiceconfig.entity.InvoiceConfig;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface InvoiceConfigMapper {

    InvoiceConfigResponse toResponse(InvoiceConfig config);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    InvoiceConfig toEntity(InvoiceConfigRequest request);

    @BeanMapping(builder = @Builder(disableBuilder = true), nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntity(InvoiceConfigRequest request, @MappingTarget InvoiceConfig config);
}
