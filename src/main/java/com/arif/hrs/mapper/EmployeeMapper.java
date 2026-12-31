package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.Employee;
import com.arif.hrs.domain.dto.EmployeeDto;
import com.arif.hrs.model.EmployeeModel;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  public EmployeeModel dtoToModel(EmployeeDto dto);

  public EmployeeDto modelToDto(EmployeeModel model);

  public EmployeeDto httpToDto(Employee http);

  public Employee dtoToHttp(EmployeeDto dto);
}
