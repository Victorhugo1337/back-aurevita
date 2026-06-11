package com.aurevita.api.modules.product.mapper;

import com.aurevita.api.modules.product.dto.*;
import com.aurevita.api.modules.product.entity.Product;
import com.aurevita.api.modules.product.entity.ProductImage;
import com.aurevita.api.modules.product.entity.ProductPrice;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "title", target = "name")
    @Mapping(source = "code", target = "sku")
    @Mapping(source = "representantPrice", target = "price")
    @Mapping(target = "brand", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "unit", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "prices", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "priceLevel", ignore = true)
    @Mapping(target = "priceLevelLabel", ignore = true)
    ProductResponse toResponse(Product product);

    @Mapping(source = "title", target = "name")
    @Mapping(source = "code", target = "sku")
    @Mapping(source = "representantPrice", target = "price")
    @Mapping(target = "brand", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "unit", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "prices", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "priceLevel", ignore = true)
    @Mapping(target = "priceLevelLabel", ignore = true)
    ProductResponse toResponseSimple(Product product);

    ProductPriceResponse toPriceResponse(ProductPrice price);

    @Mapping(source = "position", target = "displayOrder")
    ProductImageResponse toImageResponse(ProductImage image);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(source = "name", target = "title")
    @Mapping(source = "sku", target = "code")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contribuitionMargin", ignore = true)
    @Mapping(target = "cost", ignore = true)
    @Mapping(target = "directorPrice", ignore = true)
    @Mapping(target = "distributorPrice", ignore = true)
    @Mapping(target = "representantPrice", ignore = true)
    @Mapping(target = "seniorPrice", ignore = true)
    @Mapping(target = "variableExpense", ignore = true)
    @Mapping(target = "weight", ignore = true)
    @Mapping(target = "discount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Product toEntity(ProductRequest request);

    @BeanMapping(builder = @Builder(disableBuilder = true), nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(source = "name", target = "title")
    @Mapping(source = "sku", target = "code")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contribuitionMargin", ignore = true)
    @Mapping(target = "cost", ignore = true)
    @Mapping(target = "directorPrice", ignore = true)
    @Mapping(target = "distributorPrice", ignore = true)
    @Mapping(target = "representantPrice", ignore = true)
    @Mapping(target = "seniorPrice", ignore = true)
    @Mapping(target = "variableExpense", ignore = true)
    @Mapping(target = "weight", ignore = true)
    @Mapping(target = "discount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdUser", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedUser", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedUser", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntity(ProductRequest request, @MappingTarget Product product);
}
