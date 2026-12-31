package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.RoleAccess;
import com.arif.hrs.domain.dto.RoleAccessDto;
import com.arif.hrs.model.RoleAccessModel;

@Mapper(componentModel = "spring")
public interface RoleAccessMapper {

  @Mapping(source = "id", target = "id")
  @Mapping(source = "access.id", target = "accessId")
  @Mapping(source = "access.name", target = "accessName")
  @Mapping(source = "role.id", target = "roleId")
  @Mapping(source = "role.name", target = "roleName")
  public RoleAccessDto modelToDto(RoleAccessModel model);

  @Mapping(source = "id", target = "id")
  @Mapping(source = "accessId", target = "access.id")
  @Mapping(source = "accessName", target = "access.name")
  @Mapping(source = "roleId", target = "role.id")
  @Mapping(source = "roleName", target = "role.name")
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  public RoleAccessModel dtoToModel(RoleAccessDto dto);

  public RoleAccess dtoToHttp(RoleAccessDto dto);

  public RoleAccessDto httpToDto(RoleAccess http);

}
