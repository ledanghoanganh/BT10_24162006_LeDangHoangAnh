package com.hoanganh.baitap10.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.hoanganh.baitap10.dto.ProductDTO;
import com.hoanganh.baitap10.entity.Product;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "userFullName", source = "user.fullname")
    @Mapping(target = "categoryId", source = "category.categoryid")
    @Mapping(target = "categoryName", source = "category.categoryname")
    @Mapping(target = "image", ignore = true)
    ProductDTO toDto(Product entity);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Product toEntity(ProductDTO dto);
}
