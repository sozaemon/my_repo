package com.arif.hrs.controllers.httpmodel;

import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class Department {

  @JsonProperty("id")
  @NotNull(message = "id is required", groups = ValidationGroups.Update.class)
  private Integer id;

  @JsonProperty("department_code")
  @NotBlank(message = "department code is required", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  @Size(max = 5, message = "department code must be at most 5 characters", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  private String departmentCode;

  @JsonProperty("department_name")
  @NotBlank(message = "department name is required", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  @Size(max = 100, message = "department name must be at most 100 characters", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  private String departmentName;

  @JsonProperty("parent_department_id")
  private Integer parentDepartmentId;

  @JsonProperty("parent_department_name")
  private String parentDepartmentName;

  @JsonProperty("active")
  private Boolean active;
}
