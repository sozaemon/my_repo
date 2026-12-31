package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.Department;
import com.arif.hrs.domain.dto.DepartmentDto;
import com.arif.hrs.model.DepartmentModel;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

  @Mapping(source = "parentDepartment.id", target = "parentDepartmentId")
  @Mapping(source = "parentDepartment.departmentName", target = "parentDepartmentName")
  DepartmentDto modelToDto(DepartmentModel model);

  @Mapping(source = "parentDepartmentId", target = "parentDepartment.id")
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  DepartmentModel dtoToModel(DepartmentDto dto);

  Department dtoToHttp(DepartmentDto dto);

  DepartmentDto httpToDto(Department http);
}
