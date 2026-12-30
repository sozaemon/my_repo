package com.arif.hrs.domain.dto;

import com.arif.hrs.domain.dto.annotations.SpecificationMapping;

import lombok.Data;

@Data
public class DepartmentDto {
  private Integer id;
  private String departmentCode;
  private String departmentName;
  @SpecificationMapping(joinTable = "parentDepartment", targetColumn = "id")
  private Integer parentDepartmentId;
  @SpecificationMapping(joinTable = "parentDepartment", targetColumn = "departmentName")
  private String parentDepartmentName;
  private Boolean active;
}
