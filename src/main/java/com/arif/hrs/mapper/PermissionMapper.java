package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.Permission;
import com.arif.hrs.domain.dto.PermissionDto;
import com.arif.hrs.model.PermissionModel;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

  Permission dtoToHttp(PermissionDto dto);

  PermissionDto httpToDto(Permission http);

  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  PermissionModel dtoToModel(PermissionDto dto);

  PermissionDto modelToDto(PermissionModel model);
}
