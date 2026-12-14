package com.hoanganh.baitap10.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.hoanganh.baitap10.dto.UserDTO;
import com.hoanganh.baitap10.entity.User;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "roleName", source = "role.name")
    @Mapping(target = "fullName", source = "fullname")
    @Mapping(target = "images", source = "avatar")
    @Mapping(target = "createdAt", source = "createddate")
    @Mapping(target = "enabled", expression = "java(entity.getStatus() == 1)")
    UserDTO toDto(User entity);

    @Mapping(target = "role", ignore = true)
    @Mapping(target = "videos", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "fullname", source = "fullName")
    @Mapping(target = "avatar", source = "images")
    @Mapping(target = "createddate", source = "createdAt")
    @Mapping(target = "status", expression = "java(dto.isEnabled() ? 1 : 0)")
    User toEntity(UserDTO dto);
}
